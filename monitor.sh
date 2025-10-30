#!/bin/bash

###############################################################################
# JVM Performance Profiler - Automated Monitoring Script
#
# This script runs the profiler in CLI mode with specified parameters
# and can be scheduled using cron for periodic monitoring.
#
# Usage:
#   ./monitor.sh [duration_seconds] [interval_seconds] [output_file]
#
# Example:
#   ./monitor.sh 300 5 performance-report.html
#
# Cron Example (run every hour):
#   0 * * * * /path/to/monitor.sh 300 5 /var/log/jvm-reports/report-$(date +\%Y\%m\%d-\%H\%M).html
###############################################################################

# Default values
DURATION=${1:-300}        # Default: 5 minutes
INTERVAL=${2:-5}          # Default: 5 seconds
OUTPUT=${3:-"jvm-performance-report-$(date +%Y%m%d-%H%M%S).html"}
JAR_FILE="target/jvm-profiler-1.0.0-jar-with-dependencies.jar"

# Colors
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo -e "${BLUE}╔══════════════════════════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║     JVM Performance Profiler - Automated Monitoring         ║${NC}"
echo -e "${BLUE}╚══════════════════════════════════════════════════════════════╝${NC}"
echo ""

# Check if JAR exists
if [ ! -f "$JAR_FILE" ]; then
    echo -e "${YELLOW}JAR file not found. Building...${NC}"
    ./build.sh
fi

# Run the profiler
echo -e "${GREEN}Starting monitoring...${NC}"
echo -e "  Duration: ${DURATION} seconds"
echo -e "  Interval: ${INTERVAL} seconds"
echo -e "  Output: ${OUTPUT}"
echo ""

java -jar "$JAR_FILE" --cli --duration "$DURATION" --interval "$INTERVAL" --output "$OUTPUT"

echo ""
echo -e "${GREEN}✓ Monitoring completed!${NC}"
echo -e "${GREEN}✓ Report saved: ${OUTPUT}${NC}"

# Optional: Send notification or email
# mail -s "JVM Performance Report" user@example.com < $OUTPUT
