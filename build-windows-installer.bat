@echo off
REM ================================================
REM 打包 Windows 安裝程式（包含 JRE）
REM 需要 Java 17 或更高版本
REM ================================================

echo.
echo ======================================
echo   建立 Windows 安裝程式
echo ======================================
echo.

REM 檢查 Java 版本
java -version 2>&1 | findstr /i "version" | findstr /i "17\|18\|19\|20\|21" >nul
if %errorlevel% neq 0 (
    echo [錯誤] 需要 Java 17 或更高版本
    echo 請先安裝 Java 17+: https://adoptium.net/
    pause
    exit /b 1
)

echo [步驟 1/4] 清理舊的建置檔案...
if exist "installer-output" rmdir /s /q installer-output
mkdir installer-output

echo [步驟 2/5] 編譯並打包 JAR...
call mvn clean package -DskipTests
if %errorlevel% neq 0 (
    echo [錯誤] Maven 打包失敗
    pause
    exit /b 1
)

echo [步驟 3/5] 準備 jpackage 輸入目錄...
if exist "jpackage-input" rmdir /s /q jpackage-input
mkdir jpackage-input
copy target\snake-keeper-1.0.0.jar jpackage-input\

echo [步驟 4/5] 使用 jpackage 建立應用程式映像...
echo 這可能需要幾分鐘，請稍候...
echo.
echo 注意：建立 exe 安裝程式需要 WiX Toolset
echo 目前建立包含 JRE 的應用程式資料夾（app-image）
echo.

jpackage ^
  --input jpackage-input ^
  --name "SnakeKeeper" ^
  --main-jar snake-keeper-1.0.0.jar ^
  --main-class org.springframework.boot.loader.launch.JarLauncher ^
  --type app-image ^
  --dest installer-output ^
  --app-version 1.0.0 ^
  --vendor "Snake Keeper Team" ^
  --description "Snake Keeper 日常管理系統" ^
  --java-options "-Dspring.profiles.active=prod"

if %errorlevel% neq 0 (
    echo [錯誤] jpackage 執行失敗
    pause
    exit /b 1
)

echo [步驟 5/5] 清理暫存檔案...
rmdir /s /q jpackage-input

echo.
echo ======================================
echo   建置完成！
echo ======================================
echo.
echo 應用程式位置: installer-output\SnakeKeeper\
echo 主程式: installer-output\SnakeKeeper\SnakeKeeper.exe
echo 資料夾大小: 約 200 MB
echo.
echo 交付給朋友時：
echo 1. 將整個 SnakeKeeper 資料夾壓縮成 .zip
echo 2. 傳送給朋友後，讓他解壓縮
echo 3. 雙擊 SnakeKeeper.exe 執行
echo 4. 開啟瀏覽器前往 http://localhost:8080/api/health
echo.
echo 注意：
echo - 不需要安裝 Java（已包含 JRE）
echo - 整個資料夾可以移動到任何位置
echo - 資料會儲存在 SnakeKeeper\app\data\ 目錄
echo.
echo ======================================

pause
