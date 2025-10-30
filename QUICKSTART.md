# 🚀 Quick Start Guide - JVM Performance Profiler

## For Absolute Beginners

### Step 1: Check Prerequisites

Open your terminal/command prompt and check if you have Java and Maven installed:

```bash
# Check Java
java -version
# Should show Java 11 or higher

# Check Maven
mvn -version
# Should show Maven 3.6 or higher
```

If not installed:
- **Windows**: Download from [Java Downloads](https://www.oracle.com/java/technologies/downloads/) and [Maven Downloads](https://maven.apache.org/download.cgi)
- **Linux**: `sudo apt install openjdk-11-jdk maven`
- **macOS**: `brew install openjdk@11 maven`

### Step 2: Build the Project

**Windows:**
```cmd
cd ko
build.bat
```

**Linux/macOS:**
```bash
cd ko
chmod +x build.sh
./build.sh
```

### Step 3: Run the Application

**Option 1: GUI Mode (Easiest)**

Windows:
```cmd
run-gui.bat
```

Linux/macOS:
```bash
java -jar target/jvm-profiler-1.0.0-jar-with-dependencies.jar
```

**Option 2: CLI Mode**

```bash
java -jar target/jvm-profiler-1.0.0-jar-with-dependencies.jar --cli --duration 60
```

### Step 4: Test with Demo App

**Terminal 1 (Run Demo App):**
```bash
# Windows
run-demo.bat

# Linux/macOS
./run-demo.sh
```

**Terminal 2 (Run Profiler):**
```bash
# Windows
run-gui.bat

# Linux/macOS  
java -jar target/jvm-profiler-1.0.0-jar-with-dependencies.jar
```

Click "▶️ Start Monitoring" in the GUI!

---

## Common Commands

### Building
```bash
mvn clean package          # Build the project
mvn test                   # Run tests only
mvn clean                  # Clean build artifacts
```

### Running
```bash
# GUI mode (default)
java -jar target/jvm-profiler-1.0.0-jar-with-dependencies.jar

# CLI mode - monitor for 5 minutes
java -jar target/jvm-profiler-1.0.0-jar-with-dependencies.jar --cli --duration 300 --interval 5

# Show help
java -jar target/jvm-profiler-1.0.0-jar-with-dependencies.jar --help
```

### Monitoring Another Java Application

```bash
# Terminal 1: Run your Java app
java -jar your-application.jar

# Terminal 2: Run profiler to monitor it
java -jar jvm-profiler.jar
```

The profiler monitors its own JVM by default, which is perfect for demonstration!

---

## Understanding the GUI

```
┌─────────────────────────────────────────────────────────┐
│  [📊 Memory] [📈 Threads] [🗑️ GC] [📝 Events] [⚠️ Alerts] │  ← Tabs
├─────────────────────────────────────────────────────────┤
│                                                         │
│  [Chart showing real-time metrics]                      │
│                                                         │
├─────────────────────────────────────────────────────────┤
│  Live Metrics Panel →    │  💾 Heap: 245 MB / 512 MB   │
│                          │  🧵 Threads: 23             │
│                          │  🖥️ CPU: 12.4%              │
├─────────────────────────────────────────────────────────┤
│  [▶️ Start] [⏸️ Stop] [📄 Report] [🗑️ Clear]  ← Controls │
└─────────────────────────────────────────────────────────┘
```

### What to Look For

✅ **Healthy Signs:**
- Heap usage < 80%
- CPU usage varies but not constantly high
- GC pause times < 100ms
- Steady thread count

⚠️ **Warning Signs:**
- Heap usage > 90% consistently
- Very frequent GC (> 10 per minute)
- Long GC pauses (> 1 second)
- Increasing memory after GC

🔴 **Critical Issues:**
- Memory leak detected alert
- GC thrashing (> 10% time in GC)
- OutOfMemoryError messages

---

## Quick Troubleshooting

### "Cannot find or load main class"
**Solution**: Rebuild the project
```bash
mvn clean package
```

### GUI doesn't start
**Solution**: Make sure Java 11+ is installed
```bash
java -version
```

### Charts not updating
**Solution**: Click "▶️ Start Monitoring" button

### Want to monitor a different app
The profiler monitors the JVM it's running in. To monitor another app, you would need to:
1. Use JMX remote connection (advanced)
2. Or run the demo app and monitor that

---

## Next Steps

1. ✅ Run the demo app and watch the metrics
2. ✅ Generate a report (click "📄 Generate Report")
3. ✅ Read the README.md for detailed features
4. ✅ Explore different tabs in the GUI
5. ✅ Try CLI mode for automated monitoring

---

## Getting Help

- 📖 Read the full [README.md](README.md)
- 💬 Check the code comments (every file is heavily commented!)
- 🐛 Issues? Check [Troubleshooting](#quick-troubleshooting)
- 📧 Still stuck? Open a GitHub issue

---

## For Your Resume

**Project Summary:**
> "Developed enterprise-grade JVM Performance Profiler with real-time monitoring, GC analysis, and automated reporting. Implemented using Java 11, JMX, Swing, and JFreeChart. Features include memory leak detection, GC thrashing identification, and comprehensive HTML reports. Includes both GUI and CLI modes for development and production use."

**Key Talking Points:**
- "Uses JMX (Java Management Extensions) to collect real-time JVM metrics"
- "Implements garbage collection analysis with memory leak detection algorithms"
- "Built professional Swing GUI with real-time charts using JFreeChart"
- "Automated monitoring via CLI mode with Unix shell scripts for cron jobs"
- "Generates comprehensive HTML reports with performance recommendations"

**During Interview:**
> "I built this profiler because I'm passionate about Java performance optimization. When I learned about [Company]'s focus on [their focus area], I wanted to demonstrate deep understanding of JVM internals. This project taught me about garbage collection algorithms, memory management, and the challenges of building production-grade monitoring tools."

---

**Happy Monitoring! 🎯**
