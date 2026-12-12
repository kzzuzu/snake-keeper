#!/bin/bash
set -euo pipefail

# 備份排程時間，可由 docker-compose.yml 的 BACKUP_CRON 覆寫
BACKUP_CRON="${BACKUP_CRON:-0 3 * * *}"

# ---------------------------------------------------------------
# 1. 把容器的環境變數寫成檔案
#    cron 觸發排程時，不會把容器的環境變數傳給子程序，
#    所以這裡先寫成一份 /etc/backup.env，
#    backup.sh 執行時再自己讀進去。
# ---------------------------------------------------------------
: > /etc/backup.env
chmod 600 /etc/backup.env
for v in DB_HOST DB_NAME BACKUP_USERNAME BACKUP_PASSWORD TZ; do
  if [ -n "${!v:-}" ]; then
    printf '%s=%q\n' "$v" "${!v}" >> /etc/backup.env
  fi
done

# ---------------------------------------------------------------
# 2. 產生 crontab
#    - PATH 要包含 /usr/local/bin，否則 cron 找不到 rclone
#    - Debian/Ubuntu 的 cron 要求 crontab 權限必須是 0600，
#      權限不對會整份被忽略
#    - backup.sh 自己會寫 /var/log/backup.log，
#      這裡把輸出導到容器的 stdout，讓 docker logs 也看得到
# ---------------------------------------------------------------
if [ -w /proc/1/fd/1 ]; then
  CRON_OUT="> /proc/1/fd/1 2>&1"
else
  CRON_OUT=">> /var/log/backup.log 2>&1"
fi

mkdir -p /var/spool/cron/crontabs
{
  echo "PATH=/usr/local/bin:/usr/bin:/bin"
  echo "SHELL=/bin/bash"
  # BACKUP_CRON 設為 disabled / off / none 時只留註解，不排任何工作
  case "${BACKUP_CRON,,}" in
    disabled|off|none|no|false)
      echo "# 自動備份已停用（BACKUP_CRON=${BACKUP_CRON}）"
      ;;
    *)
      echo "${BACKUP_CRON} bash /backup.sh ${CRON_OUT}"
      ;;
  esac
} > /var/spool/cron/crontabs/root
chown root:root /var/spool/cron/crontabs/root
chmod 600 /var/spool/cron/crontabs/root

touch /var/log/backup.log

case "${BACKUP_CRON,,}" in
  disabled|off|none|no|false)
    echo "[entrypoint] 自動備份已停用（BACKUP_CRON=${BACKUP_CRON}）"
    echo "[entrypoint] 仍可手動執行：docker compose exec backup bash /backup.sh"
    ;;
  *)
    echo "[entrypoint] 備份排程已設定：${BACKUP_CRON}（時區 ${TZ:-UTC}，現在時間 $(date)）"
    ;;
esac

if ! rclone listremotes 2>/dev/null | grep -q "^gcrypt:"; then
  echo "==========================================="
  echo "尚未設定 Google Drive 加密備份（gcrypt），請依 docs/rclone設定流程.md 執行："
  echo "  docker compose exec backup rclone config"
  echo "設定完成後備份將依上述排程自動執行"
  echo "==========================================="
fi

exec cron -f -L 15
