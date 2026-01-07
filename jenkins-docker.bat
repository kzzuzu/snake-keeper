@echo off
REM Jenkins Docker Management Script for Windows
REM Usage: jenkins-docker.bat [start|stop|restart|logs|status|backup|restore|cleanup|help]

setlocal enabledelayedexpansion

set COMPOSE_FILE=docker-compose.jenkins.yml
set CONTAINER_NAME=snake-keeper-jenkins
set BACKUP_DIR=jenkins-backup

if "%1"=="" goto help
if "%1"=="start" goto start
if "%1"=="stop" goto stop
if "%1"=="restart" goto restart
if "%1"=="logs" goto logs
if "%1"=="status" goto status
if "%1"=="backup" goto backup
if "%1"=="restore" goto restore
if "%1"=="cleanup" goto cleanup
if "%1"=="help" goto help
goto help

:start
echo Starting Jenkins...
docker compose -f %COMPOSE_FILE% up -d --build
if errorlevel 1 (
    echo Failed to start Jenkins
    exit /b 1
)
echo.
echo Jenkins is starting up...
echo Please wait for 30-60 seconds for Jenkins to fully initialize.
echo.
timeout /t 5 /nobreak >nul
echo Checking if Jenkins is ready...
docker logs %CONTAINER_NAME% 2>&1 | findstr /C:"Jenkins is fully up and running"
if errorlevel 1 (
    echo Jenkins is still starting. You can check the logs with: jenkins-docker.bat logs
) else (
    echo Jenkins is ready!
)
echo.
echo Access Jenkins at: http://localhost:8090/jenkins
echo.
echo To get the initial admin password, run:
echo docker exec %CONTAINER_NAME% cat /var/jenkins_home/secrets/initialAdminPassword
echo.
goto end

:stop
echo Stopping Jenkins...
docker compose -f %COMPOSE_FILE% stop
echo Jenkins stopped.
goto end

:restart
echo Restarting Jenkins...
docker compose -f %COMPOSE_FILE% restart
echo Jenkins restarted.
goto end

:logs
echo Showing Jenkins logs (Ctrl+C to exit)...
docker compose -f %COMPOSE_FILE% logs -f
goto end

:status
echo Checking Jenkins status...
docker ps --filter "name=%CONTAINER_NAME%"
goto end

:backup
echo Creating backup of Jenkins data...
if not exist %BACKUP_DIR% mkdir %BACKUP_DIR%
set BACKUP_FILE=%BACKUP_DIR%\jenkins-backup-%DATE:~0,4%%DATE:~5,2%%DATE:~8,2%-%TIME:~0,2%%TIME:~3,2%%TIME:~6,2%.tar.gz
set BACKUP_FILE=%BACKUP_FILE: =0%
docker run --rm -v snake-keeper-jenkins-home:/backup-vol -v %CD%\%BACKUP_DIR%:/backup alpine tar czf /backup/backup.tar.gz -C /backup-vol .
echo Backup created: %BACKUP_FILE%
goto end

:restore
if "%2"=="" (
    echo Usage: jenkins-docker.bat restore [backup-file]
    echo Example: jenkins-docker.bat restore jenkins-backup\backup.tar.gz
    exit /b 1
)
echo Restoring Jenkins from backup: %2
echo WARNING: This will overwrite all current Jenkins data!
set /p confirm="Are you sure? (yes/no): "
if /i not "%confirm%"=="yes" (
    echo Restore cancelled.
    exit /b 0
)
docker compose -f %COMPOSE_FILE% down
docker run --rm -v snake-keeper-jenkins-home:/backup-vol -v %CD%:/backup alpine sh -c "rm -rf /backup-vol/* && tar xzf /backup/%2 -C /backup-vol"
docker compose -f %COMPOSE_FILE% up -d
echo Restore completed.
goto end

:cleanup
echo WARNING: This will remove Jenkins container and all data!
set /p confirm="Are you sure? (yes/no): "
if /i not "%confirm%"=="yes" (
    echo Cleanup cancelled.
    exit /b 0
)
echo Removing Jenkins...
docker compose -f %COMPOSE_FILE% down -v
echo Jenkins and all data removed.
goto end

:help
echo Jenkins Docker Management Script
echo.
echo Usage: jenkins-docker.bat [command]
echo.
echo Commands:
echo   start    - Start Jenkins container
echo   stop     - Stop Jenkins container
echo   restart  - Restart Jenkins container
echo   logs     - Show Jenkins logs
echo   status   - Show Jenkins container status
echo   backup   - Create backup of Jenkins data
echo   restore  - Restore Jenkins from backup
echo   cleanup  - Remove Jenkins and all data
echo   help     - Show this help message
echo.
goto end

:end
endlocal
