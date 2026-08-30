FROM ubuntu:22.04

ENV DEBIAN_FRONTEND=noninteractive
ENV TZ=Asia/Taipei

RUN apt-get update && apt-get install -y --no-install-recommends \
   ca-certificates mysql-client curl unzip tzdata cron \
   && curl -fsSL https://downloads.rclone.org/rclone-current-linux-amd64.zip -o /tmp/rclone.zip \
   && unzip /tmp/rclone.zip -d /tmp/rclone \
   && mv /tmp/rclone/rclone-*/rclone /usr/local/bin/rclone \
   && rm -rf /tmp/rclone /tmp/rclone.zip \
   && rm -rf /var/lib/apt/lists/*

COPY backup.sh /backup.sh
COPY entrypoint.sh /entrypoint.sh
RUN chmod +x /backup.sh /entrypoint.sh

# crontab 改由 entrypoint.sh 於容器啟動時產生
# （排程時間來自 BACKUP_CRON，這樣改時間不必重新 build）
RUN mkdir -p /var/spool/cron/crontabs

ENTRYPOINT ["/entrypoint.sh"]
