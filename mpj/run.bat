@echo off
:: ============================================================
::  Campus Energy Intelligence System — Run Script
::  Launches the application after compiling.
:: ============================================================

echo.
echo  [CEIS] Starting Campus Energy Intelligence System...
echo.

if not exist out (
    echo  [INFO] /out/ folder not found. Running compile first...
    call compile.bat
    if %ERRORLEVEL% NEQ 0 exit /b 1
)

set CP=out;lib\*

java -cp "%CP%" main.Main

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo  [ERROR] Application exited with error code %ERRORLEVEL%.
    pause
)
