@echo off
chcp 65001 > nul

:: Get absolute paths for SmartFM project and out directory
set "PROJECT_DIR=%~dp0"
set "OUT_DIR=%PROJECT_DIR%out"
set "SANDBOX_DIR=%PROJECT_DIR%..\sandbox"

:: Check if compiled (including DateStrategy)
if not exist "%OUT_DIR%\strategy\DateStrategy.class" (
    echo [INFO] Build files incomplete or missing. Running build.bat first...
    call "%PROJECT_DIR%build.bat"
    if %errorlevel% neq 0 exit /b %errorlevel%
)

echo [1/4] Resetting clean showcase sandbox folder...
if exist "%SANDBOX_DIR%" rmdir /s /q "%SANDBOX_DIR%"
mkdir "%SANDBOX_DIR%"

echo [2/4] Populating sample files for presentation showcase...
:: 1. Create existing subdirectory (Composite Pattern size & tree showcase)
mkdir "%SANDBOX_DIR%\archive"
echo Project Report Notes - OOP Final Presentation > "%SANDBOX_DIR%\archive\meeting_notes.txt"
echo Budget Plan 2026 > "%SANDBOX_DIR%\archive\budget.xlsx"

:: 2. Place mixed files in root directory (organize by extension showcase)
echo Smart File Manager Showcase Guide > "%SANDBOX_DIR%\report.pdf"
echo public class Demo { public static void main(String[] args) {} } > "%SANDBOX_DIR%\Demo.java"
echo fake_image_binary_data_12345 > "%SANDBOX_DIR%\diagram.png"
echo raw_config_without_extension > "%SANDBOX_DIR%\LICENSE"

echo [3/4] Setting custom modified dates for --by-date showcase...
powershell -NoProfile -Command ^
  "(Get-Item '%SANDBOX_DIR%\report.pdf').LastWriteTime = '2026-10-15 10:00:00';" ^
  "(Get-Item '%SANDBOX_DIR%\Demo.java').LastWriteTime = '2026-11-20 14:30:00';" ^
  "(Get-Item '%SANDBOX_DIR%\diagram.png').LastWriteTime = '2026-11-25 09:15:00';" ^
  "(Get-Item '%SANDBOX_DIR%\LICENSE').LastWriteTime = '2026-12-05 18:00:00';"

echo [4/4] Starting Smart File Manager inside sandbox...
echo ====================================================
cd /d "%SANDBOX_DIR%"
java -Dstdout.encoding=UTF-8 -cp "%OUT_DIR%" Main

:: Return to original project directory after exit
cd /d "%PROJECT_DIR%"
