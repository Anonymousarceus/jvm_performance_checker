# 🎯 JVM Performance Profiler & Monitoring System

<div align="center">

![Java Version](https://img.shields.io/badge/Java-11%2B-orange)
![Maven](https://img.shields.io/badge/Maven-3.6%2B-blue)
![License](https://img.shields.io/badge/License-MIT-green)
![Platform](https://img.shields.io/badge/Platform-Windows%20%7C%20Linux%20%7C%20macOS-lightgrey)

**Enterprise-grade Java application for real-time JVM performance monitoring, garbage collection analysis, and automated reporting**

[Features](#-features) • [Quick Start](#-quick-start) • [Installation](#-installation) • [Usage](#-usage) • [Screenshots](#-screenshots) • [Architecture](#-architecture)

</div>

---

## 📖 About

The **JVM Performance Profiler** is a comprehensive monitoring solution built specifically for understanding and optimizing Java application performance. It provides deep insights into JVM internals including heap memory management, garbage collection behavior, thread activity, and CPU utilization.

### Why This Project?

Built with a focus on **Java performance** and **JVM internals**, this project demonstrates:

- ✅ Deep understanding of **JVM architecture** and memory management
- ✅ Expertise in **garbage collection** algorithms and optimization
- ✅ Proficiency in **JMX (Java Management Extensions)** for monitoring
- ✅ Real-world application of **multithreading** and **concurrent programming**
- ✅ Professional **GUI development** with Swing and JFreeChart
- ✅ **Unix shell scripting** for automation and deployment
- ✅ **Performance analysis** and **optimization** skills

> 💡 **Perfect for**: Demonstrating Java expertise for positions focused on JVM performance, backend optimization, and enterprise Java development.

---

## ✨ Features

### 🔍 Core Monitoring Capabilities

#### 1. **Real-Time Metrics Collection**
- **Heap Memory**: Track used, committed, and maximum heap sizes
- **Non-Heap Memory**: Monitor metaspace, code cache, and class loading
- **CPU Usage**: Real-time process CPU utilization
- **Thread Management**: Live thread count, daemon threads, and peak threads
- **Class Loading**: Loaded, unloaded, and total class counts

#### 2. **Advanced Garbage Collection Analysis**
- 🗑️ **GC Event Tracking**: Monitor all garbage collection events with detailed metrics
- ⚡ **Pause Time Analysis**: Identify long GC pauses that affect application responsiveness
- 🔍 **Memory Leak Detection**: Automated detection of potential memory leaks
- 📊 **GC Efficiency**: Calculate collection efficiency and overhead
- 🎯 **GC Thrashing Detection**: Identify when too much time is spent in GC

#### 3. **Professional GUI Dashboard**
- 📈 **Real-Time Charts**: Live visualization of all metrics with JFreeChart
- 🎨 **Modern Interface**: Clean, professional Swing-based UI
- 📊 **Multiple Views**: Tabbed interface for memory, CPU, threads, and GC
- 🚦 **Live Alerts**: Real-time warnings for performance issues
- 💾 **Data Export**: Generate comprehensive HTML reports

#### 4. **CLI Mode for Production**
- 🖥️ **Headless Monitoring**: Perfect for servers without GUI
- ⏱️ **Scheduled Monitoring**: Integration with cron for automated checks
- 📄 **Automatic Reporting**: Generate reports on completion
- 🔄 **Progress Tracking**: Real-time console output with progress bars

#### 5. **Intelligent Recommendations**
- 💡 **Performance Suggestions**: Actionable recommendations for optimization
- ⚠️ **Issue Detection**: Automatic identification of performance bottlenecks
- 🎯 **JVM Tuning Advice**: Suggestions for heap size, GC algorithms, etc.

---

## 🚀 Quick Start

### Prerequisites

- **Java Development Kit (JDK)** 11 or higher
- **Apache Maven** 3.6 or higher
- 2GB RAM minimum (4GB recommended)

### One-Command Setup

```bash
# Clone the repository
git clone https://github.com/yourusername/jvm-profiler.git
cd jvm-profiler

# Build the project (Unix/Linux/macOS)
chmod +x build.sh
./build.sh

# Windows (PowerShell)
mvn clean package
```

### Launch GUI Mode

```bash
# Unix/Linux/macOS
java -jar target/jvm-profiler-1.0.0-jar-with-dependencies.jar

# Windows
java -jar target\jvm-profiler-1.0.0-jar-with-dependencies.jar
```

### Launch CLI Mode

```bash
# Monitor for 5 minutes, sample every 5 seconds
java -jar target/jvm-profiler-1.0.0-jar-with-dependencies.jar --cli --duration 300 --interval 5 --output report.html
```

---

## 📦 Installation

### Step 1: Install Prerequisites

#### On Windows:
1. Install [Java JDK 11+](https://www.oracle.com/java/technologies/downloads/)
2. Install [Apache Maven](https://maven.apache.org/download.cgi)
3. Add Java and Maven to PATH

#### On Linux/macOS:
```bash
# Ubuntu/Debian
sudo apt update
sudo apt install openjdk-11-jdk maven

# macOS (with Homebrew)
brew install openjdk@11 maven

# Verify installation
java -version
mvn -version
```

### Step 2: Build the Project

```bash
# Navigate to project directory
cd jvm-profiler

# Build with Maven
mvn clean package

# The executable JAR will be created in: target/jvm-profiler-1.0.0-jar-with-dependencies.jar
```

### Step 3: Verify Installation

```bash
# Check if JAR was created
ls -lh target/*.jar

# Test the application
java -jar target/jvm-profiler-1.0.0-jar-with-dependencies.jar --help
```

---

## 💻 Usage

### GUI Mode (Interactive Monitoring)

Perfect for development and interactive analysis:

```bash
java -jar jvm-profiler.jar
```

**GUI Features:**
1. **Start Monitoring**: Click "▶️ Start Monitoring" to begin
2. **View Charts**: Navigate tabs to see different metrics
3. **Check Alerts**: Monitor the "⚠️ Alerts" tab for recommendations
4. **Generate Report**: Click "📄 Generate Report" to create HTML report
5. **Stop Monitoring**: Click "⏸️ Stop Monitoring" when done

### CLI Mode (Headless Monitoring)

Perfect for production servers and automated monitoring:

#### Basic Usage
```bash
# Monitor for 1 minute
java -jar jvm-profiler.jar --cli --duration 60

# Monitor for 10 minutes with 10-second intervals
java -jar jvm-profiler.jar --cli --duration 600 --interval 10

# Custom output file
java -jar jvm-profiler.jar --cli --duration 300 --interval 5 --output my-report.html
```

#### Automated Monitoring with Cron

Add to your crontab (`crontab -e`):

```bash
# Monitor every hour (5-minute session)
0 * * * * /path/to/monitor.sh 300 5 /var/log/jvm-reports/report-$(date +\%Y\%m\%d-\%H\%M).html

# Monitor every 30 minutes
*/30 * * * * /path/to/monitor.sh 180 5 /var/log/jvm-reports/report-$(date +\%Y\%m\%d-\%H\%M).html

# Daily comprehensive monitoring at midnight
0 0 * * * /path/to/monitor.sh 3600 10 /var/log/jvm-reports/daily-report-$(date +\%Y\%m\%d).html
```

### Using Shell Scripts

The project includes convenient shell scripts for common tasks:

#### Build Script
```bash
chmod +x build.sh
./build.sh
```

#### Monitoring Script
```bash
chmod +x monitor.sh
./monitor.sh 300 5 report.html
```

#### Demo Application
```bash
# Run demo app (creates load for testing profiler)
chmod +x run-demo.sh
./run-demo.sh

# In another terminal, run the profiler to monitor the demo
java -jar jvm-profiler.jar
```

---

## 📊 Understanding the Metrics

### Memory Metrics

| Metric | Description | Healthy Range |
|--------|-------------|---------------|
| **Heap Used** | Current memory used by Java objects | < 80% of max |
| **Heap Committed** | Memory guaranteed to be available | - |
| **Heap Max** | Maximum heap size (-Xmx setting) | Based on application |
| **Non-Heap** | Metaspace, code cache, etc. | Monitor growth |

### Garbage Collection Metrics

| Metric | Description | Healthy Range |
|--------|-------------|---------------|
| **GC Count** | Total number of collections | Depends on workload |
| **GC Time** | Total time spent in GC | < 5% of runtime |
| **Pause Time** | Duration of each GC pause | < 100ms for minor, < 1s for major |
| **GC Frequency** | Collections per minute | Lower is better |
| **GC Efficiency** | % of memory reclaimed | > 50% |

### Performance Indicators

| Indicator | Meaning | Action |
|-----------|---------|--------|
| 🟢 **GOOD** | All metrics healthy | Continue monitoring |
| 🟡 **WARNING** | Some metrics concerning | Review recommendations |
| 🔴 **CRITICAL** | Performance issues detected | Immediate action needed |

---

## 🎨 Screenshots

### Main Dashboard
```
╔══════════════════════════════════════════════════════════════╗
║       JVM Performance Profiler & Monitor v1.0.0              ║
╚══════════════════════════════════════════════════════════════╝

[📊 Memory] [📈 Threads & CPU] [🗑️ GC] [📝 Events] [⚠️ Alerts]

Live Metrics:                    Memory Chart:
⏱️  Uptime: 00:05:32             [Real-time line chart showing
💾 Heap: 245.3 MB / 512.0 MB      heap used vs heap max over time]
    (47.9% used)
🧵 Threads: 23 (Peak: 28)
🖥️  CPU: 12.4%
🗑️  GC: 15 collections

[▶️ Start] [⏸️ Stop] [📄 Report] [🗑️ Clear]
```

### CLI Mode Output
```
╔═══════════════════════════════════════════════════════════╗
║    JVM Performance Profiler - CLI Monitoring Started     ║
╚═══════════════════════════════════════════════════════════╝

🔄 Monitoring in progress...

[████████████████████████░░░░░░░░░░░░░░░░] 60% | Sample 36/60 | ETA: 2m 0s | Heap: 68.2% | CPU: 15.3% | Threads: 25 | GC: 12

✅ Monitoring completed!
📊 Generating performance report...
✅ Report generated: jvm-performance-report.html
```

---

## 🏗️ Architecture

### Project Structure

```
jvm-profiler/
├── src/main/java/com/jvminsights/
│   ├── JVMProfilerMain.java              # Main entry point
│   ├── model/
│   │   ├── JVMMetrics.java               # Metrics data model
│   │   └── GCEvent.java                  # GC event model
│   ├── collector/
│   │   └── JMXMetricsCollector.java      # JMX-based metrics collection
│   ├── analyzer/
│   │   └── GarbageCollectionAnalyzer.java # GC analysis engine
│   ├── gui/
│   │   └── PerformanceMonitorGUI.java    # Swing GUI dashboard
│   ├── cli/
│   │   └── CLIMonitor.java               # CLI monitoring mode
│   ├── report/
│   │   └── ReportGenerator.java          # HTML report generator
│   └── demo/
│       └── DemoApplication.java          # Demo workload generator
├── src/main/resources/
│   └── log4j2.xml                        # Logging configuration
├── pom.xml                                # Maven dependencies
├── build.sh                               # Build automation script
├── monitor.sh                             # Monitoring automation script
├── run-demo.sh                            # Demo application launcher
└── README.md                              # This file
```

### Technology Stack

| Technology | Purpose | Why Used |
|------------|---------|----------|
| **Java 11** | Core language | LTS version with modern features |
| **JMX** | Metrics collection | Built-in JVM monitoring |
| **Swing** | GUI framework | Lightweight, no external dependencies |
| **JFreeChart** | Visualization | Professional charts |
| **Log4j2** | Logging | Comprehensive logging |
| **Apache Commons CLI** | Command-line parsing | Robust CLI handling |
| **Maven** | Build tool | Dependency management |
| **Bash** | Automation scripts | Unix/Linux integration |

### Key Design Patterns

1. **Observer Pattern**: GUI updates based on metrics changes
2. **Strategy Pattern**: Different monitoring modes (GUI vs CLI)
3. **Builder Pattern**: Metrics and report construction
4. **Singleton Pattern**: Metrics collector instance
5. **Factory Pattern**: Creating different visualizations

---

## 🧪 Testing the Profiler

### Using the Demo Application

The project includes a demo application that generates various workloads:

```bash
# Terminal 1: Run the demo application
java -Xmx512m -Xms256m -cp target/jvm-profiler-1.0.0-jar-with-dependencies.jar com.jvminsights.demo.DemoApplication

# Terminal 2: Run the profiler to monitor it
java -jar target/jvm-profiler-1.0.0-jar-with-dependencies.jar
```

The demo app creates:
- **Memory pressure** through object allocation
- **CPU load** through mathematical computations
- **GC events** through memory cycling
- **Thread activity** with multiple worker threads
- **Collection operations** with List/Map manipulation

### Testing Scenarios

#### 1. Memory Leak Simulation
```bash
# Modify DemoApplication to not clear lists
# Watch the profiler detect the memory leak
```

#### 2. GC Thrashing
```bash
# Run with very small heap
java -Xmx128m -cp target/jvm-profiler-1.0.0-jar-with-dependencies.jar com.jvminsights.demo.DemoApplication
```

#### 3. High CPU Usage
```bash
# Increase CPU workload threads in DemoApplication
```

---

## 📈 Performance Optimization Tips

Based on profiler insights, here are common optimization strategies:

### 1. Heap Size Tuning

```bash
# If heap usage consistently high (>80%)
java -Xmx2g -Xms1g -jar your-application.jar

# Monitor with profiler to find optimal size
```

### 2. GC Algorithm Selection

```bash
# For low-latency applications (< 100ms pauses)
java -XX:+UseG1GC -jar your-application.jar

# For throughput-oriented applications
java -XX:+UseParallelGC -jar your-application.jar

# For ultra-low latency (Java 15+)
java -XX:+UseZGC -jar your-application.jar
```

### 3. GC Tuning Parameters

```bash
# Increase young generation size (reduces minor GC frequency)
java -XX:NewRatio=2 -jar your-application.jar

# Set GC pause time goal (G1GC)
java -XX:MaxGCPauseMillis=200 -jar your-application.jar
```

### 4. Metaspace Tuning

```bash
# If seeing metaspace growth
java -XX:MetaspaceSize=256m -XX:MaxMetaspaceSize=512m -jar your-application.jar
```

---

## 🎓 Learning Resources

Understanding the profiler's output requires knowledge of:

### JVM Internals
- [Oracle JVM Specification](https://docs.oracle.com/javase/specs/jvms/se11/html/index.html)
- [JVM Memory Model](https://www.oracle.com/technical-resources/articles/javase/vmoptions.html)
- [Garbage Collection Algorithms](https://www.oracle.com/technical-resources/articles/java/g1gc.html)

### Performance Tuning
- [Java Performance Tuning Guide](https://docs.oracle.com/javase/8/docs/technotes/guides/performance/)
- [GC Tuning Best Practices](https://www.oracle.com/technical-resources/articles/java/g1gc.html)

### Monitoring Tools
- [JMX Documentation](https://docs.oracle.com/javase/tutorial/jmx/)
- [JConsole User Guide](https://docs.oracle.com/javase/8/docs/technotes/guides/management/jconsole.html)
- [VisualVM](https://visualvm.github.io/)

---

## 🔧 Troubleshooting

### Common Issues

#### Issue: "OutOfMemoryError" when running profiler
**Solution**: Increase heap size for the profiler itself
```bash
java -Xmx1g -jar jvm-profiler.jar
```

#### Issue: Charts not updating in GUI
**Solution**: Check if monitoring is started. Click "▶️ Start Monitoring"

#### Issue: "Could not get CPU usage"
**Solution**: This is normal on some platforms. CPU metric may show as 0.0%

#### Issue: No GC events detected
**Solution**: Application may not be generating enough garbage. Use demo app to test.

#### Issue: Report generation fails
**Solution**: Ensure write permissions for output directory

---

## 🤝 Contributing

Contributions are welcome! Here's how you can help:

1. **Fork** the repository
2. Create a **feature branch** (`git checkout -b feature/AmazingFeature`)
3. **Commit** your changes (`git commit -m 'Add some AmazingFeature'`)
4. **Push** to the branch (`git push origin feature/AmazingFeature`)
5. Open a **Pull Request**

### Development Guidelines

- Follow Java coding conventions
- Add comprehensive comments (see existing code)
- Write unit tests for new features
- Update README with new features
- Test on multiple platforms if possible

---

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

## 👨‍💻 Author

**Your Name**
- GitHub: [@yourusername](https://github.com/yourusername)
- LinkedIn: [Your Profile](https://linkedin.com/in/yourprofile)
- Email: your.email@example.com

---

## 🙏 Acknowledgments

- **JFreeChart** for excellent charting library
- **Apache Commons** for robust utilities
- **Log4j** team for logging framework
- **Azul Systems** for inspiration in JVM performance focus
- Java community for continuous learning resources

---

## 📚 Use Cases & Applications

This profiler is ideal for:

✅ **Development**: Identify performance issues early  
✅ **Production Monitoring**: Track JVM health in live systems  
✅ **Performance Testing**: Analyze application under load  
✅ **Capacity Planning**: Understand resource requirements  
✅ **Troubleshooting**: Diagnose memory leaks and GC issues  
✅ **Education**: Learn JVM internals hands-on  
✅ **Interviews**: Demonstrate Java expertise  

---

## 🌟 Star History

If you find this project useful, please consider giving it a ⭐ on GitHub!

---

## 📞 Support

Need help? Here's how to get support:

1. 📖 Check the [documentation](#) first
2. 🐛 [Open an issue](https://github.com/yourusername/jvm-profiler/issues) for bugs
3. 💡 [Start a discussion](https://github.com/yourusername/jvm-profiler/discussions) for questions
4. 📧 Email for private inquiries

---

<div align="center">

### Built with ❤️ for Java Performance

**[⬆ Back to Top](#-jvm-performance-profiler--monitoring-system)**

</div>
