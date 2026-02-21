#!/bin/bash
# 在 Primary 初始化時建立 Replication 帳號
# 此 script 由 docker-entrypoint-initdb.d 自動執行

set -e

echo "[replication] 建立 replication 帳號: ${REPLICATION_USER}"

mysql -u root -p"${MYSQL_ROOT_PASSWORD}" <<EOF
CREATE USER IF NOT EXISTS '${REPLICATION_USER}'@'%'
    IDENTIFIED WITH mysql_native_password BY '${REPLICATION_PASSWORD}';
GRANT REPLICATION SLAVE ON *.* TO '${REPLICATION_USER}'@'%';
FLUSH PRIVILEGES;
EOF

echo "[replication] 帳號建立完成"
