@echo off
setlocal
set SRC_MAIN=src\main\java
set SRC_TEST=src\test\java
set OUT=target\classes
set TEST_OUT=target\test-classes
set LIB=lib

if not exist "%LIB%\junit-4.13.2.jar" (
    echo JUnit not found. Run setup.bat first.
    exit /b 1
)

call compile.bat
if errorlevel 1 exit /b 1

if not exist "%TEST_OUT%" mkdir "%TEST_OUT%"

echo Compiling tests...
dir /s /b "%SRC_TEST%\*.java" > test-sources.txt
javac -encoding UTF-8 -source 1.8 -target 1.8 -cp "%OUT%;%LIB%\*" -d "%TEST_OUT%" @test-sources.txt
if errorlevel 1 (
    echo Test compilation failed.
    del test-sources.txt 2>nul
    exit /b 1
)
del test-sources.txt

echo.
echo Running unit tests...
java -cp "%OUT%;%TEST_OUT%;%LIB%\*" org.junit.runner.JUnitCore ^
  com.airlinereservation.util.ValidationUtilTest ^
  com.airlinereservation.util.PasswordUtilTest ^
  com.airlinereservation.util.SeatLayoutFactoryTest ^
  com.airlinereservation.service.AuthServiceTest ^
  com.airlinereservation.service.FlightServiceTest
endlocal
