@echo off
REM ############################################################################
REM JVM Performance Profiler - Run Demo Application (Windows)
REM ############################################################################

set JAR_FILE=target\jvm-profiler-1.0.0-jar-with-dependencies.jar

echo.
echo ========================================================================
echo       JVM Performance Profiler - Demo Application
echo ========================================================================
echo.

if not exist "%JAR_FILE%" (
    echo JAR file not found. Building project...
    call build.bat
)

echo Starting demo application...
echo This will create load for testing the profiler.
echo.
echo Run the profiler in another window to monitor this app!
echo.

REM Run with moderate heap to show GC activity
java -Xmx512m -Xms256m -cp %JAR_FILE% com.jvminsights.demo.DemoApplication
