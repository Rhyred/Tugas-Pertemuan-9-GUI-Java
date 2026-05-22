@echo off
echo ===================================================
echo Compiling Java 17 GUI Application...
echo ===================================================
if not exist "bin" mkdir "bin"
javac -d bin -cp "lib/*" --release 17 src/main/java/com/robi/app/*.java
if %errorlevel% neq 0 (
    echo [ERROR] Compilation FAILED!
    pause
    exit /b %errorlevel%
)
echo [SUCCESS] Compilation successful. Output in bin/
echo ===================================================
