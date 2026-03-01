#!/bin/bash
set -e
echo "[replica-setup] 開始設定主從複製..."

# 等待 Primary 就緒
until mysql -h "${MYSQL_PRIMARY_HOST}" -u root -p"${MYSQL_ROOT_PASSWORD}" -e "SELECT 1" > /dev/null 2>&1; do
    echo "[replica-setup] 等待 Primary (${MYSQL_PRIMARY_HOST})..."
    sleep 2
done
echo "[replica-setup] Primary 就緒"

# 等待 Replica 就緒
until mysql -h "${MYSQL_REPLICA_HOST}" -u root -p"${MYSQL_ROOT_PASSWORD}" -e "SELECT 1" > /dev/null 2>&1; do
    echo "[replica-setup] 等待 Replica (${MYSQL_REPLICA_HOST})..."
    sleep 2
done
echo "[replica-setup] Replica 就緒"

# 若複製已在正常運行（重啟場景），直接結束，避免重複匯入 dump 造成 GTID 衝突
IO_RUNNING=$(mysql -h "${MYSQL_REPLICA_HOST}" -u root -p"${MYSQL_ROOT_PASSWORD}" \
    -e "SHOW REPLICA STATUS\G" 2>/dev/null | grep "Replica_IO_Running:" | awk '{print $2}')
SQL_RUNNING=$(mysql -h "${MYSQL_REPLICA_HOST}" -u root -p"${MYSQL_ROOT_PASSWORD}" \
    -e "SHOW REPLICA STATUS\G" 2>/dev/null | grep "Replica_SQL_Running:" | awk '{print $2}')
if [ "$IO_RUNNING" = "Yes" ] && [ "$SQL_RUNNING" = "Yes" ]; then
    echo "[replica-setup] 複製已在正常運行，跳過初始化"
    exit 0
fi

# 從 Primary dump 資料並匯入 Replica
echo "[replica-setup] 同步 Primary 資料到 Replica..."
mysqldump -h "${MYSQL_PRIMARY_HOST}" -u root -p"${MYSQL_ROOT_PASSWORD}" \
    --all-databases \
    --master-data=2 \
    --single-transaction \
    --flush-privileges \
    | mysql -h "${MYSQL_REPLICA_HOST}" -u root -p"${MYSQL_ROOT_PASSWORD}"
echo "[replica-setup] 資料同步完成"

# 明確在 Replica 上建立應用程式帳號（避免 dump 匯入不完整導致 Access Denied）
echo "[replica-setup] 確保應用程式帳號存在於 Replica..."
mysql -h "${MYSQL_REPLICA_HOST}" -u root -p"${MYSQL_ROOT_PASSWORD}" <<EOF
CREATE USER IF NOT EXISTS '${DB_USERNAME}'@'%' IDENTIFIED BY '${DB_PASSWORD}';
GRANT SELECT ON ${DB_NAME}.* TO '${DB_USERNAME}'@'%';
FLUSH PRIVILEGES;
EOF
echo "[replica-setup] 應用程式帳號設定完成"

# 設定 Replica 連線資訊並啟動（使用 GTID auto-position）
echo "[replica-setup] 設定複製來源..."
mysql -h "${MYSQL_REPLICA_HOST}" -u root -p"${MYSQL_ROOT_PASSWORD}" <<EOF
STOP REPLICA;
RESET REPLICA ALL;
CHANGE REPLICATION SOURCE TO
    SOURCE_HOST='${MYSQL_PRIMARY_HOST}',
    SOURCE_PORT=3306,
    SOURCE_USER='${REPLICATION_USER}',
    SOURCE_PASSWORD='${REPLICATION_PASSWORD}',
    SOURCE_AUTO_POSITION=1;
START REPLICA;
EOF

echo "[replica-setup] 複製啟動，確認狀態..."
sleep 3
mysql -h "${MYSQL_REPLICA_HOST}" -u root -p"${MYSQL_ROOT_PASSWORD}" \
    -e "SHOW REPLICA STATUS\G" | grep -E "Replica_IO_Running|Replica_SQL_Running|Seconds_Behind_Source|Seconds_Behind_Source"

echo "[replica-setup] 設定完成"