@echo off
setlocal EnableDelayedExpansion
set LIB_DIR=lib

if not exist "%LIB_DIR%" mkdir "%LIB_DIR%"

call :download "https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.3.0/mysql-connector-j-8.3.0.jar" "%LIB_DIR%\mysql-connector-j-8.3.0.jar"
call :download "https://repo1.maven.org/maven2/com/zaxxer/HikariCP/4.0.3/HikariCP-4.0.3.jar" "%LIB_DIR%\HikariCP-4.0.3.jar"
call :download "https://repo1.maven.org/maven2/org/slf4j/slf4j-api/1.7.36/slf4j-api-1.7.36.jar" "%LIB_DIR%\slf4j-api-1.7.36.jar"
call :download "https://repo1.maven.org/maven2/org/slf4j/slf4j-simple/1.7.36/slf4j-simple-1.7.36.jar" "%LIB_DIR%\slf4j-simple-1.7.36.jar"
call :download "https://repo1.maven.org/maven2/junit/junit/4.13.2/junit-4.13.2.jar" "%LIB_DIR%\junit-4.13.2.jar"
call :download "https://repo1.maven.org/maven2/org/hamcrest/hamcrest-core/1.3/hamcrest-core-1.3.jar" "%LIB_DIR%\hamcrest-core-1.3.jar"

if not exist db.properties (
    copy db.properties.example db.properties
    echo Created db.properties - edit MySQL username and password before running.
) else (
    echo db.properties already exists.
)

echo.
echo Dependencies ready in %LIB_DIR%\
echo.
echo Next steps:
echo 1. Start MySQL and create database:  CREATE DATABASE airline_reservation;
echo 2. Edit db.properties with your MySQL password
echo 3. Run run.bat
echo.
echo Admin panel: Main menu -^> 8, default PIN: admin123
exit /b 0

:download
set "URL=%~1"
set "OUT=%~2"
if exist "%OUT%" (
    echo [OK] %OUT%
    goto :eof
)
echo Downloading %OUT% ...
curl -L -o "%OUT%" "%URL%" 2>nul
if not exist "%OUT%" (
    powershell -NoProfile -Command "[Net.ServicePointManager]::SecurityProtocol=[Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri '%URL%' -OutFile '%OUT%' -UseBasicParsing"
)
if not exist "%OUT%" (
    echo [FAIL] %OUT%
    echo Download manually: %URL%
    exit /b 1
)
echo [OK] %OUT%
goto :eof
