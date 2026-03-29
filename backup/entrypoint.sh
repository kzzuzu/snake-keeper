#!/bin/bash
set -euo pipefail

if ! rclone listremotes 2>/dev/null | grep -q "gdrive:"; then
  echo "==========================================="
  echo "尚未設定 Google Drive，請執行："
  echo "  docker compose exec backup rclone config"
  echo "設定完成後備份將於每天凌晨 2 點自動執行"
  echo "==========================================="
fi

exec crond -f -l 8
