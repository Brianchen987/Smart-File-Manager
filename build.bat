@echo off
chcp 65001 > nul
echo [1/2] Cleaning old build files...
if exist out rmdir /s /q out
mkdir out

echo [2/2] Compiling Smart File Manager...
javac -encoding UTF-8 -d out Main.java model\*.java command\*.java cli\*.java strategy\*.java

if %errorlevel% neq 0 (
    echo.
    echo [ERROR] Compilation failed! Please check the errors above.
    pause
    exit /b %errorlevel%
)

echo.
echo [SUCCESS] Build completed successfully!