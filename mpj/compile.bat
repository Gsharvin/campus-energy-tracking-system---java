@echo off
:: ============================================================
::  Campus Energy Intelligence System — Compile Script
::  Compiles all Java source files into the /out/ directory.
::  Requires: JDK 11+ on PATH, MySQL JDBC jar in /lib/
:: ============================================================

echo.
echo  [CEIS] Compiling Campus Energy Intelligence System...
echo  -------------------------------------------------------

:: Create output directory
if not exist out mkdir out
if not exist reports mkdir reports
if not exist data    mkdir data

:: Build classpath — include lib directory for JDBC
set CP=.;lib\*

:: Collect all source files
set SOURCES=^
 src\utils\AppConstants.java ^
 src\utils\EnergyCalculator.java ^
 src\models\Device.java ^
 src\models\ElectricalDevice.java ^
 src\models\HVACDevice.java ^
 src\models\LightingDevice.java ^
 src\models\EnergyRecord.java ^
 src\db\DatabaseManager.java ^
 src\fileio\ReportGenerator.java ^
 src\services\EnergyService.java ^
 src\gui\UITheme.java ^
 src\gui\DashboardPanel.java ^
 src\gui\DevicePanel.java ^
 src\gui\AnalyticsPanel.java ^
 src\gui\ReportPanel.java ^
 src\gui\MainFrame.java ^
 src\main\Main.java

:: Compile
javac -cp "%CP%" -d out -encoding UTF-8 %SOURCES%

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo  [ERROR] Compilation FAILED.
    echo  Make sure JDK 11+ is installed and on your PATH.
    echo  Also ensure mysql-connector-j-*.jar is in /lib/
    echo.
    pause
    exit /b 1
)

echo.
echo  [OK] Compilation successful! Classes written to /out/
echo  Run the app with:  run.bat
echo.
pause
