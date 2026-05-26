@echo off
if not exist db.properties (
    echo db.properties not found. Run setup.bat first.
    exit /b 1
)
call compile.bat
if errorlevel 1 exit /b 1
java -cp "target\classes;lib\*" com.airlinereservation.Main
