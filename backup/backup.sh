#!/bin/bash
set -euo pipefail

DB_HOST="${DB_HOST:-mysql-primary}"
BACKUP_DIR="/opt/snake-keeper/backups"
RCLONE_REMOTE="gdrive:snake-keeper-backups"
RETENTION_DAYS=7

TIMESTAMP=$(date +"%Y%m%d_%H%M%S")
FILENAME="snakekeeper_${TIMESTAMP}.sql.gz"
mkdir -p "$BACKUP_DIR"

echo "[$(date)] 開始備份..."

# 1. dump 並壓縮
mysqldump -h"${DB_HOST}" -u"${BACKUP_USERNAME}" -p"${BACKUP_PASSWORD}" \
  --single-transaction --routines --triggers --set-gtid-purged=OFF \
  "${DB_NAME}" | gzip > "$BACKUP_DIR/$FILENAME"

echo "[$(date)] dump 完成: $FILENAME ($(du -sh "$BACKUP_DIR/$FILENAME" | cut -f1))"

# 2. 上傳到 Google Drive
rclone copy "$BACKUP_DIR/$FILENAME" "$RCLONE_REMOTE"
echo "[$(date)] 上傳完成"

# 3. 刪除本地 7 天前的備份
find "$BACKUP_DIR" -name "snakekeeper_*.sql.gz" -mtime +${RETENTION_DAYS} -delete
echo "[$(date)] 本地舊備份清除完成"

# 4. 刪除 Google Drive 上 7 天前的備份
rclone delete "$RCLONE_REMOTE" \
  --min-age "${RETENTION_DAYS}d" \
  --include "snakekeeper_*.sql.gz"
echo "[$(date)] Google Drive 舊備份清除完成"

echo "[$(date)] 備份完成"
