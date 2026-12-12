#!/bin/bash
# -E：讓 ERR trap 在函式內也生效，才抓得到失敗發生在哪一行
set -Eeuo pipefail

# ---------------------------------------------------------------
# 設定載入
# cron 執行時不會帶入容器的環境變數，
# 這裡從 entrypoint.sh 產生的檔案載入帳號密碼等設定。
# ---------------------------------------------------------------
if [ -f /etc/backup.env ]; then
  set -a
  . /etc/backup.env
  set +a
fi

# cron 預設的 PATH 不含 /usr/local/bin，會找不到 rclone
export PATH="/usr/local/bin:/usr/bin:/bin"

DB_HOST="${DB_HOST:-mysql-primary}"
BACKUP_DIR="/opt/snake-keeper/backups"
# gcrypt 是包在 gdrive 外層的 rclone crypt 遠端，上傳時自動加密
# 實際存放位置：gdrive:snake-keeper-backups-crypt（設定方式見 docs/rclone設定流程.md）
RCLONE_REMOTE="gcrypt:"
RETENTION_DAYS=7

LOG_FILE="/var/log/backup.log"
LOG_MAX_BYTES=$((5 * 1024 * 1024))   # 超過 5MB 就輪替，避免無限長大

# ---------------------------------------------------------------
# 記錄用的小工具
# ---------------------------------------------------------------
ts()   { date '+%Y-%m-%d %H:%M:%S'; }
log()  { echo "[$(ts)] [INFO ] $*"; }
warn() { echo "[$(ts)] [WARN ] $*"; }
err()  { echo "[$(ts)] [ERROR] $*"; }

# 目前執行到哪個階段，出錯時用來指出失敗位置
STEP="啟動"

# 已知原因的失敗：印出說明後結束
die() {
  local m
  for m in "$@"; do err "$m"; done
  err "失敗階段：${STEP}"
  err "===== 備份結束（失敗）$(ts) ====="
  exit 1
}

# 非預期的失敗（某個指令回傳非 0）：印出行號
on_error() {
  local code=$1 line=$2
  err "-----------------------------------------------"
  err "備份失敗（非預期錯誤）"
  err "  失敗階段：${STEP}"
  err "  失敗位置：backup.sh 第 ${line} 行"
  err "  結束碼　：${code}"
  err "  上方最近幾行訊息通常就是真正的原因"
  err "===== 備份結束（失敗）$(ts) ====="
  exit "$code"
}

# ---------------------------------------------------------------
# 主流程
# ---------------------------------------------------------------
main() {
  # ERR trap 設在 main 之內：main 是在 pipeline 的子行程執行，
  # 設在外層會導致同一個錯誤被印兩次
  trap 'on_error $? $LINENO' ERR

  local TIMESTAMP FILENAME FILEPATH SIZE REMOTE_COUNT LOCAL_COUNT
  local v cmd line deleted
  local -a rc

  log "===== 備份開始 ====="
  log "執行方式：$([ -t 1 ] && echo '手動執行' || echo 'cron 自動執行')"

  # --- 檢查必要設定 -------------------------------------------
  STEP="檢查環境變數"
  local missing=0
  for v in DB_HOST DB_NAME BACKUP_USERNAME BACKUP_PASSWORD; do
    if [ -z "${!v:-}" ]; then
      err "環境變數 ${v} 未設定"
      missing=1
    fi
  done
  if [ "$missing" -ne 0 ]; then
    die "設定不完整，備份中止。" \
        "請確認 docker-compose.yml 的 backup 服務環境變數，" \
        "以及 /etc/backup.env 是否有正確產生（由 entrypoint.sh 於容器啟動時建立）"
  fi
  # 密碼不記錄內容，只記錄長度，方便判斷是否有讀到
  log "設定檢查通過：DB_HOST=${DB_HOST} DB_NAME=${DB_NAME} USER=${BACKUP_USERNAME} PASS=已設定(${#BACKUP_PASSWORD} 字元)"

  # --- 檢查所需指令 -------------------------------------------
  STEP="檢查所需指令"
  for cmd in mysqldump mysqladmin gzip rclone find du; do
    command -v "$cmd" >/dev/null 2>&1 \
      || die "找不到指令：${cmd}（目前 PATH=${PATH}）"
  done
  log "指令檢查通過（rclone: $(command -v rclone)）"

  # --- 檢查 rclone 遠端設定 -----------------------------------
  STEP="檢查 rclone 遠端設定"
  if ! rclone listremotes 2>&1 | grep -q '^gcrypt:'; then
    die "rclone 尚未設定 gcrypt 加密遠端，請依 docs/rclone設定流程.md 設定：" \
        "  docker compose exec backup rclone config" \
        "目前已設定的遠端：$(rclone listremotes 2>&1 | tr '\n' ' ')"
  fi
  log "rclone 遠端檢查通過：${RCLONE_REMOTE}"

  # --- 測試資料庫連線 -----------------------------------------
  STEP="測試資料庫連線"
  if ! mysqladmin --no-defaults -h"${DB_HOST}" -u"${BACKUP_USERNAME}" -p"${BACKUP_PASSWORD}" ping >/dev/null 2>&1; then
    die "無法連線到資料庫 ${DB_HOST}（帳號 ${BACKUP_USERNAME}）" \
        "請確認 mysql-primary 容器是否正常，以及備份帳號密碼是否正確"
  fi
  log "資料庫連線正常：${DB_HOST}"

  # --- 1. dump 並壓縮 -----------------------------------------
  STEP="匯出資料庫（mysqldump）"
  TIMESTAMP=$(date +"%Y%m%d_%H%M%S")
  FILENAME="snakekeeper_${TIMESTAMP}.sql.gz"
  FILEPATH="${BACKUP_DIR}/${FILENAME}"
  mkdir -p "$BACKUP_DIR"

  log "開始匯出資料庫 ${DB_NAME} → ${FILENAME}"
  local dump_err
  dump_err="$(mktemp)"
  set +e
  mysqldump --no-defaults -h"${DB_HOST}" -u"${BACKUP_USERNAME}" -p"${BACKUP_PASSWORD}" \
    --single-transaction --routines --triggers \
    "${DB_NAME}" 2>"$dump_err" | gzip > "$FILEPATH"
  rc=("${PIPESTATUS[@]}")     # 必須一次抓完，後續指令會覆寫 PIPESTATUS
  set -e

  # mysqldump 的訊息（警告或錯誤）逐行記錄下來
  if [ -s "$dump_err" ]; then
    while IFS= read -r line; do warn "mysqldump: ${line}"; done < "$dump_err"
  fi
  rm -f "$dump_err"

  if [ "${rc[0]:-1}" -ne 0 ]; then
    rm -f "$FILEPATH"
    die "mysqldump 失敗（結束碼 ${rc[0]:-?}），原因請見上方 mysqldump 訊息"
  fi
  if [ "${rc[1]:-1}" -ne 0 ]; then
    rm -f "$FILEPATH"
    die "gzip 壓縮失敗（結束碼 ${rc[1]:-?}），可能是磁碟空間不足"
  fi

  STEP="檢查匯出檔案"
  [ -s "$FILEPATH" ] || die "匯出的檔案是空的：${FILEPATH}"
  SIZE=$(du -h "$FILEPATH" | cut -f1)
  log "匯出完成：${FILENAME}（${SIZE}）"

  # --- 2. 上傳到 Google Drive ---------------------------------
  STEP="上傳到 Google Drive"
  log "開始上傳 ${FILENAME} → ${RCLONE_REMOTE}"
  rclone copy "$FILEPATH" "$RCLONE_REMOTE" --stats-one-line --stats=30s -v 2>&1 \
    | while IFS= read -r line; do log "rclone: ${line}"; done
  log "上傳完成"

  STEP="確認雲端檔案"
  if rclone lsf "$RCLONE_REMOTE" 2>/dev/null | grep -qx "$FILENAME"; then
    log "已確認雲端存在該檔案：${FILENAME}"
  else
    die "上傳指令沒有回報錯誤，但雲端找不到 ${FILENAME}，請人工確認"
  fi

  # --- 3. 清除本地舊備份 --------------------------------------
  STEP="清除本地舊備份"
  deleted=$(find "$BACKUP_DIR" -name "snakekeeper_*.sql.gz" -mtime +${RETENTION_DAYS} -print -delete | wc -l)
  LOCAL_COUNT=$(find "$BACKUP_DIR" -name "snakekeeper_*.sql.gz" | wc -l)
  log "本地舊備份清除完成：刪除 ${deleted} 個，保留 ${LOCAL_COUNT} 個"

  # --- 4. 清除雲端舊備份 --------------------------------------
  STEP="清除 Google Drive 舊備份"
  rclone delete "$RCLONE_REMOTE" \
    --min-age "${RETENTION_DAYS}d" \
    --include "snakekeeper_*.sql.gz" -v 2>&1 \
    | while IFS= read -r line; do log "rclone: ${line}"; done
  REMOTE_COUNT=$(rclone lsf "$RCLONE_REMOTE" --include "snakekeeper_*.sql.gz" 2>/dev/null | wc -l)
  log "雲端舊備份清除完成，雲端目前保留 ${REMOTE_COUNT} 個備份"

  STEP="完成"
  log "===== 備份成功完成 ====="
}

# ---------------------------------------------------------------
# 日誌輪替：太大就留一份舊的重新開始
# ---------------------------------------------------------------
if [ -f "$LOG_FILE" ] && [ "$(stat -c%s "$LOG_FILE")" -gt "$LOG_MAX_BYTES" ]; then
  mv -f "$LOG_FILE" "${LOG_FILE}.1"
fi
touch "$LOG_FILE"

# 所有輸出（含錯誤）同時寫進 log 檔和畫面。
# 用 pipeline 而非 exec，確保腳本結束前 tee 一定把內容寫完。
main 2>&1 | tee -a "$LOG_FILE"
exit "${PIPESTATUS[0]}"
