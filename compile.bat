@echo off
setlocal
set SRC=src\main\java
set OUT=target\classes
set RES=src\main\resources
set LIB=lib
set MAIN=com.airlinereservation.Main

if not exist "%LIB%\mysql-connector-j-8.3.0.jar" (
    echo Dependencies missing. Run setup.bat first.
    exit /b 1
)
if not exist "%LIB%\HikariCP-4.0.3.jar" (
    echo HikariCP missing. Run setup.bat first.
    exit /b 1
)

if not exist "%OUT%" mkdir "%OUT%"

echo Compiling Airplane Reservation System...
dir /s /b "%SRC%\*.java" > sources.txt
javac -encoding UTF-8 -source 1.8 -target 1.8 -cp "%LIB%\*" -d "%OUT%" @sources.txt
if errorlevel 1 (
    echo Compilation failed.
    del sources.txt 2>nul
    exit /b 1
)
del sources.txt

if exist "%RES%" xcopy /Y /Q "%RES%\*" "%OUT%\" >nul 2>&1
if exist db.properties xcopy /Y /Q db.properties "%OUT%\" >nul 2>&1

echo.
echo Build successful. Run with:
echo   java -cp "%OUT%;%LIB%\*" %MAIN%
endlocal
