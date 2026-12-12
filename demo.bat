@echo off
chcp 65001 > nul

REM 取得 SmartFM 專案與 out 的絕對路徑
set "PROJECT_DIR=%~dp0"
set "OUT_DIR=%PROJECT_DIR%out"
set "SANDBOX_DIR=%PROJECT_DIR%..\sandbox"

REM 檢查是否已經編譯過（包含最新的 OrganizeCommand）
if not exist "%OUT_DIR%\command\OrganizeCommand.class" (
    echo [INFO] Build files incomplete or missing. Running build.bat first...
    call "%PROJECT_DIR%build.bat"
    if %errorlevel% neq 0 exit /b %errorlevel%
)

echo [1/3] Resetting clean showcase sandbox folder...
if exist "%SANDBOX_DIR%" rmdir /s /q "%SANDBOX_DIR%"
mkdir "%SANDBOX_DIR%"

echo [2/3] Populating sample files for presentation showcase...
REM 1. 建立既有子目錄（展示 Composite Pattern 遞迴計算大小與 tree 階層）
mkdir "%SANDBOX_DIR%\archive"
echo Project Report Notes - OOP Final Presentation > "%SANDBOX_DIR%\archive\meeting_notes.txt"
echo Budget Plan 2026 > "%SANDBOX_DIR%\archive\budget.xlsx"

REM 2. 在根目錄放入各類型散亂檔案（一執行 organize 就能分類出 4 個資料夾！）
echo Smart File Manager Showcase Guide > "%SANDBOX_DIR%\report.pdf"
echo public class Demo { public static void main(String[] args) {} } > "%SANDBOX_DIR%\Demo.java"
echo fake_image_binary_data_12345 > "%SANDBOX_DIR%\diagram.png"
echo raw_config_without_extension > "%SANDBOX_DIR%\LICENSE"

echo [3/3] Starting Smart File Manager inside sandbox...
echo ====================================================
cd /d "%SANDBOX_DIR%"
java -Dstdout.encoding=UTF-8 -cp "%OUT_DIR%" Main

REM 程式結束 (輸入 exit) 後自動切回原本的專案目錄
cd /d "%PROJECT_DIR%"