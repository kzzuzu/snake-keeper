FROM alpine:3.19

RUN apk add --no-cache bash mysql-client rclone dcron tzdata

ENV TZ=Asia/Taipei

COPY backup.sh /backup.sh
COPY entrypoint.sh /entrypoint.sh
RUN chmod +x /backup.sh /entrypoint.sh

RUN echo "0 3 * * * bash /backup.sh >> /var/log/backup.log 2>&1" > /etc/crontabs/root

ENTRYPOINT ["/entrypoint.sh"]
