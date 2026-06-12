@echo off
echo ==================================================
echo   Compiling Stock Trading Platform...
echo ==================================================
if not exist bin mkdir bin
javac -d bin src/platform/model/*.java src/platform/service/*.java src/platform/TradingPlatform.java
if %errorlevel% neq 0 (
    echo.
    echo [ERROR] Compilation failed!
    pause
    exit /b %errorlevel%
)
echo.
echo ==================================================
echo   Starting Stock Trading Platform...
echo ==================================================
java -cp bin platform.TradingPlatform
pause
