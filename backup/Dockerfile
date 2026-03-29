FROM alpine:3.19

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

RUN mkdir -p /var/spool/cron/crontabs && \
echo "0 3 * * * bash /backup.sh >> /var/log/backup.log 2>&1" > /var/spool/cron/crontabs/root

ENTRYPOINT ["/entrypoint.sh"]
