@echo off
chcp 65001 > nul

REM 取得 SmartFM 專案與 out 的絕對路徑
set "PROJECT_DIR=%~dp0"
set "OUT_DIR=%PROJECT_DIR%out"
set "SANDBOX_DIR=%PROJECT_DIR%..\sandbox"

REM 檢查是否已經編譯過
if not exist "%OUT_DIR%\Main.class" (
    echo [INFO] 'out' folder not found. Running build.bat first...
    call "%PROJECT_DIR%build.bat"
    if %errorlevel% neq 0 exit /b %errorlevel%
)

echo [1/3] Resetting clean sandbox folder...
if exist "%SANDBOX_DIR%" rmdir /s /q "%SANDBOX_DIR%"
mkdir "%SANDBOX_DIR%"

echo [2/3] Populating sample files for presentation demo...
mkdir "%SANDBOX_DIR%\docs"
mkdir "%SANDBOX_DIR%\src"
echo Welcome to Smart File Manager Demo! > "%SANDBOX_DIR%\readme.txt"
echo Project Report Notes - OOP Final Presentation > "%SANDBOX_DIR%\docs\notes.txt"
echo Budget Plan 2026 > "%SANDBOX_DIR%\docs\plan.txt"
echo public class App {} > "%SANDBOX_DIR%\src\App.java"

echo [3/3] Starting Smart File Manager inside sandbox...
echo ====================================================
cd /d "%SANDBOX_DIR%"
java -Dstdout.encoding=UTF-8 -cp "%OUT_DIR%" Main

REM 程式結束 (輸入 exit) 後自動切回原本的專案目錄
cd /d "%PROJECT_DIR%"