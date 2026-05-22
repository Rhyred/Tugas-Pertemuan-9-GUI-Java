@echo off
echo ===================================================
echo Launching Java 17 GUI Application...
echo ===================================================
java -cp "bin;lib/*" com.robi.app.MainApp
if %errorlevel% neq 0 (
    echo [ERROR] Application exited with error code %errorlevel%
    pause
    exit /b %errorlevel%
)
