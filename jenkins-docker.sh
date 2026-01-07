#!/bin/bash
# Jenkins Docker Management Script for Linux/Mac
# Usage: ./jenkins-docker.sh [start|stop|restart|logs|status|backup|restore|cleanup|help]

set -e

COMPOSE_FILE="docker-compose.jenkins.yml"
CONTAINER_NAME="snake-keeper-jenkins"
BACKUP_DIR="jenkins-backup"

start() {
    echo "Starting Jenkins..."
    docker compose -f "$COMPOSE_FILE" up -d --build

    echo ""
    echo "Jenkins is starting up..."
    echo "Please wait for 30-60 seconds for Jenkins to fully initialize."
    echo ""
    sleep 5

    echo "Checking if Jenkins is ready..."
    if docker logs "$CONTAINER_NAME" 2>&1 | grep -q "Jenkins is fully up and running"; then
        echo "Jenkins is ready!"
    else
        echo "Jenkins is still starting. You can check the logs with: ./jenkins-docker.sh logs"
    fi

    echo ""
    echo "Access Jenkins at: http://localhost:8090/jenkins"
    echo ""
    echo "To get the initial admin password, run:"
    echo "docker exec $CONTAINER_NAME cat /var/jenkins_home/secrets/initialAdminPassword"
    echo ""
}

stop() {
    echo "Stopping Jenkins..."
    docker compose -f "$COMPOSE_FILE" stop
    echo "Jenkins stopped."
}

restart() {
    echo "Restarting Jenkins..."
    docker compose -f "$COMPOSE_FILE" restart
    echo "Jenkins restarted."
}

logs() {
    echo "Showing Jenkins logs (Ctrl+C to exit)..."
    docker compose -f "$COMPOSE_FILE" logs -f
}

status() {
    echo "Checking Jenkins status..."
    docker ps --filter "name=$CONTAINER_NAME"
}

backup() {
    echo "Creating backup of Jenkins data..."
    mkdir -p "$BACKUP_DIR"
    BACKUP_FILE="$BACKUP_DIR/jenkins-backup-$(date +%Y%m%d-%H%M%S).tar.gz"
    docker run --rm \
        -v snake-keeper-jenkins-home:/backup-vol \
        -v "$(pwd)/$BACKUP_DIR":/backup \
        alpine tar czf /backup/backup.tar.gz -C /backup-vol .
    mv "$BACKUP_DIR/backup.tar.gz" "$BACKUP_FILE"
    echo "Backup created: $BACKUP_FILE"
}

restore() {
    if [ -z "$1" ]; then
        echo "Usage: ./jenkins-docker.sh restore [backup-file]"
        echo "Example: ./jenkins-docker.sh restore jenkins-backup/backup.tar.gz"
        exit 1
    fi

    echo "Restoring Jenkins from backup: $1"
    echo "WARNING: This will overwrite all current Jenkins data!"
    read -p "Are you sure? (yes/no): " confirm
    if [ "$confirm" != "yes" ]; then
        echo "Restore cancelled."
        exit 0
    fi

    docker compose -f "$COMPOSE_FILE" down
    docker run --rm \
        -v snake-keeper-jenkins-home:/backup-vol \
        -v "$(pwd)":/backup \
        alpine sh -c "rm -rf /backup-vol/* && tar xzf /backup/$1 -C /backup-vol"
    docker compose -f "$COMPOSE_FILE" up -d
    echo "Restore completed."
}

cleanup() {
    echo "WARNING: This will remove Jenkins container and all data!"
    read -p "Are you sure? (yes/no): " confirm
    if [ "$confirm" != "yes" ]; then
        echo "Cleanup cancelled."
        exit 0
    fi

    echo "Removing Jenkins..."
    docker compose -f "$COMPOSE_FILE" down -v
    echo "Jenkins and all data removed."
}

help() {
    cat <<EOF
Jenkins Docker Management Script

Usage: ./jenkins-docker.sh [command]

Commands:
  start    - Start Jenkins container
  stop     - Stop Jenkins container
  restart  - Restart Jenkins container
  logs     - Show Jenkins logs
  status   - Show Jenkins container status
  backup   - Create backup of Jenkins data
  restore  - Restore Jenkins from backup
  cleanup  - Remove Jenkins and all data
  help     - Show this help message

EOF
}

case "$1" in
    start)
        start
        ;;
    stop)
        stop
        ;;
    restart)
        restart
        ;;
    logs)
        logs
        ;;
    status)
        status
        ;;
    backup)
        backup
        ;;
    restore)
        restore "$2"
        ;;
    cleanup)
        cleanup
        ;;
    help|"")
        help
        ;;
    *)
        echo "Unknown command: $1"
        help
        exit 1
        ;;
esac
