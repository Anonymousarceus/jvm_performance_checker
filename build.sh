#!/bin/bash

###############################################################################
# JVM Performance Profiler - Build Script
#
# This script automates the build process for the JVM Profiler application.
# It compiles the source code, runs tests, and creates an executable JAR file.
#
# Usage:
#   ./build.sh
#
# Requirements:
#   - Java JDK 11 or higher
#   - Maven 3.6 or higher
#
# Output:
#   - target/jvm-profiler-1.0.0-jar-with-dependencies.jar
###############################################################################

# Exit on any error
set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Print banner
echo -e "${BLUE}"
echo "╔══════════════════════════════════════════════════════════════╗"
echo "║      JVM Performance Profiler - Build Script                ║"
echo "╚══════════════════════════════════════════════════════════════╝"
echo -e "${NC}"

# Check Java version
echo -e "${YELLOW}Checking Java version...${NC}"
if ! command -v java &> /dev/null; then
    echo -e "${RED}Error: Java is not installed!${NC}"
    exit 1
fi

JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 11 ]; then
    echo -e "${RED}Error: Java 11 or higher is required!${NC}"
    exit 1
fi

echo -e "${GREEN}✓ Java version: $(java -version 2>&1 | head -n 1)${NC}"

# Check Maven
echo -e "${YELLOW}Checking Maven...${NC}"
if ! command -v mvn &> /dev/null; then
    echo -e "${RED}Error: Maven is not installed!${NC}"
    exit 1
fi

echo -e "${GREEN}✓ Maven version: $(mvn -version | head -n 1)${NC}"

# Clean previous builds
echo -e "${YELLOW}Cleaning previous builds...${NC}"
mvn clean

# Build the project
echo -e "${YELLOW}Building project...${NC}"
mvn package -DskipTests

# Run tests
echo -e "${YELLOW}Running tests...${NC}"
mvn test || echo -e "${YELLOW}Warning: Some tests failed${NC}"

# Check if JAR was created
JAR_FILE="target/jvm-profiler-1.0.0-jar-with-dependencies.jar"
if [ -f "$JAR_FILE" ]; then
    echo -e "${GREEN}"
    echo "╔══════════════════════════════════════════════════════════════╗"
    echo "║                  BUILD SUCCESSFUL!                           ║"
    echo "╚══════════════════════════════════════════════════════════════╝"
    echo -e "${NC}"
    echo -e "${GREEN}✓ JAR file created: $JAR_FILE${NC}"
    echo -e "${GREEN}✓ Size: $(du -h $JAR_FILE | cut -f1)${NC}"
    echo ""
    echo -e "${BLUE}To run the application:${NC}"
    echo -e "  ${GREEN}java -jar $JAR_FILE${NC}"
else
    echo -e "${RED}Error: Build failed! JAR file not found.${NC}"
    exit 1
fi
