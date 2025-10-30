@echo off
REM ############################################################################
REM JVM Performance Profiler - Build Script for Windows
REM
REM This script builds the project on Windows using Maven
REM ############################################################################

echo.
echo ========================================================================
echo       JVM Performance Profiler - Build Script
echo ========================================================================
echo.

REM Check if Maven is installed
where mvn >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Maven is not installed or not in PATH!
    echo Please install Maven from https://maven.apache.org/download.cgi
    pause
    exit /b 1
)

REM Check if Java is installed
where java >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Java is not installed or not in PATH!
    echo Please install Java JDK 11+ from https://www.oracle.com/java/technologies/downloads/
    pause
    exit /b 1
)

echo Checking Java version...
java -version
echo.

echo Checking Maven version...
mvn -version
echo.

echo Cleaning previous builds...
call mvn clean

echo.
echo Building project...
call mvn package -DskipTests

echo.
if exist "target\jvm-profiler-1.0.0-jar-with-dependencies.jar" (
    echo ========================================================================
    echo                     BUILD SUCCESSFUL!
    echo ========================================================================
    echo.
    echo JAR file created: target\jvm-profiler-1.0.0-jar-with-dependencies.jar
    echo.
    echo To run the application:
    echo   java -jar target\jvm-profiler-1.0.0-jar-with-dependencies.jar
    echo.
) else (
    echo ========================================================================
    echo                     BUILD FAILED!
    echo ========================================================================
    echo.
    echo Please check the error messages above.
    pause
    exit /b 1
)

pause
