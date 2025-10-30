#!/bin/bash

###############################################################################
# JVM Performance Profiler - Demo Runner
#
# This script runs the demo application to generate load for testing
# the profiler.
#
# Usage:
#   ./run-demo.sh
###############################################################################

JAR_FILE="target/jvm-profiler-1.0.0-jar-with-dependencies.jar"

# Colors
GREEN='\033[0;32m'
BLUE='\033[0;34m'
NC='\033[0m'

echo -e "${BLUE}╔══════════════════════════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║           JVM Performance Profiler - Demo App               ║${NC}"
echo -e "${BLUE}╚══════════════════════════════════════════════════════════════╝${NC}"
echo ""

# Check if JAR exists
if [ ! -f "$JAR_FILE" ]; then
    echo -e "${GREEN}Building project...${NC}"
    ./build.sh
fi

echo -e "${GREEN}Starting demo application...${NC}"
echo ""

# Run demo with moderate heap size to show GC activity
java -Xmx512m -Xms256m -cp "$JAR_FILE" com.jvminsights.demo.DemoApplication
