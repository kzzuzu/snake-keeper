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

# 從 Primary dump 資料並匯入 Replica
echo "[replica-setup] 同步 Primary 資料到 Replica..."
mysqldump -h "${MYSQL_PRIMARY_HOST}" -u root -p"${MYSQL_ROOT_PASSWORD}" \
    --all-databases \
    --master-data=2 \
    --single-transaction \
    --flush-privileges \
    | mysql -h "${MYSQL_REPLICA_HOST}" -u root -p"${MYSQL_ROOT_PASSWORD}"
echo "[replica-setup] 資料同步完成"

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