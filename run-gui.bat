@echo off
REM ############################################################################
REM JVM Performance Profiler - Run GUI (Windows)
REM ############################################################################

set JAR_FILE=target\jvm-profiler-1.0.0-jar-with-dependencies.jar

echo.
echo ========================================================================
echo       JVM Performance Profiler - Starting GUI
echo ========================================================================
echo.



if not exist "%JAR_FILE%" (
    echo JAR file not found. Building project...
    call build.bat
)

echo Launching Performance Monitor GUI...
echo.

java -jar %JAR_FILE%


