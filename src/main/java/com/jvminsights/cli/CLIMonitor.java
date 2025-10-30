package com.jvminsights.cli;

import com.jvminsights.analyzer.GarbageCollectionAnalyzer;
import com.jvminsights.collector.JMXMetricsCollector;
import com.jvminsights.model.JVMMetrics;
import com.jvminsights.report.ReportGenerator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * CLIMonitor - Command-line interface for headless JVM monitoring.
 * 
 * This class provides non-interactive monitoring capabilities, perfect for:
 * - Production servers without GUI
 * - Automated monitoring scripts
 * - Scheduled performance checks
 * - CI/CD pipeline integration
 * - Background monitoring tasks
 * 
 * Features:
 * - Progress indicator during monitoring
 * - Real-time console output of key metrics
 * - Automatic report generation on completion
 * - Configurable duration and sampling interval
 * - Graceful shutdown on interruption
 * 
 * Unlike the GUI which provides continuous monitoring, CLI mode:
 * - Runs for a specified duration
 * - Generates a report automatically
 * - Exits when complete
 * 
 * @author JVM Insights Team
 * @version 1.0.0
 */
public class CLIMonitor {
    
    private static final Logger logger = LogManager.getLogger(CLIMonitor.class);
    
    // Monitoring configuration
    private final int durationSeconds;      // How long to monitor
    private final int intervalSeconds;      // How often to sample
    private final String outputFile;        // Where to save report
    
    // Core components
    private final JMXMetricsCollector metricsCollector;
    private final GarbageCollectionAnalyzer gcAnalyzer;
    
    // Data storage
    private final List<JVMMetrics> metricsHistory;
    
    // Monitoring state
    private volatile boolean isRunning;
    private LocalDateTime startTime;
    
    /**
     * Constructor - Initialize CLI monitor with configuration.
     * 
     * @param durationSeconds How long to monitor (in seconds)
     * @param intervalSeconds How often to collect samples (in seconds)
     * @param outputFile Path to save the generated report
     */
    public CLIMonitor(int durationSeconds, int intervalSeconds, String outputFile) {
        this.durationSeconds = durationSeconds;
        this.intervalSeconds = intervalSeconds;
        this.outputFile = outputFile;
        
        this.metricsCollector = new JMXMetricsCollector();
        this.gcAnalyzer = new GarbageCollectionAnalyzer();
        this.metricsHistory = new ArrayList<>();
        this.isRunning = false;
        
        logger.info("CLI Monitor initialized - duration: {}s, interval: {}s, output: {}", 
            durationSeconds, intervalSeconds, outputFile);
    }
    
    /**
     * Start monitoring process.
     * 
     * This method:
     * 1. Displays initial information
     * 2. Collects metrics at specified intervals
     * 3. Shows progress and key metrics
     * 4. Generates report on completion
     * 
     * @throws Exception If monitoring or report generation fails
     */
    public void start() throws Exception {
        isRunning = true;
        startTime = LocalDateTime.now();
        
        // Display initial info
        displayInitialInfo();
        
        // Setup shutdown hook for graceful termination (Ctrl+C handling)
        setupShutdownHook();
        
        // Calculate number of samples to collect
        int totalSamples = durationSeconds / intervalSeconds;
        int currentSample = 0;
        
        System.out.println("🔄 Monitoring in progress...\n");
        
        // Main monitoring loop
        while (isRunning && currentSample < totalSamples) {
            try {
                // Collect metrics
                JVMMetrics metrics = metricsCollector.collectMetrics();
                metricsHistory.add(metrics);
                
                // Analyze GC
                gcAnalyzer.analyzeGarbageCollection(metrics);
                
                // Display current sample info
                currentSample++;
                displaySampleInfo(currentSample, totalSamples, metrics);
                
                // Sleep until next sample (unless we're done)
                if (currentSample < totalSamples && isRunning) {
                    Thread.sleep(intervalSeconds * 1000L);
                }
                
            } catch (InterruptedException e) {
                logger.info("Monitoring interrupted");
                break;
            } catch (Exception e) {
                logger.error("Error collecting metrics", e);
                System.err.println("⚠️  Error collecting sample " + currentSample + ": " + e.getMessage());
            }
        }
        
        // Monitoring complete - generate report
        if (isRunning) {
            System.out.println("\n✅ Monitoring completed!");
            generateFinalReport();
        } else {
            System.out.println("\n⚠️  Monitoring stopped early.");
        }
    }
    
    /**
     * Display initial monitoring information.
     */
    private void displayInitialInfo() {
        System.out.println("┌─────────────────────────────────────────────────────────────┐");
        System.out.println("│           JVM Performance Monitoring Started               │");
        System.out.println("└─────────────────────────────────────────────────────────────┘");
        System.out.println();
        
        // Display JVM information
        System.out.println("📋 JVM Information:");
        System.out.println("   " + metricsCollector.getJvmInfo());
        System.out.println("   Garbage Collectors: " + String.join(", ", metricsCollector.getGarbageCollectorNames()));
        System.out.println();
        
        // Display monitoring configuration
        System.out.println("⚙️  Monitoring Configuration:");
        System.out.println("   Duration: " + durationSeconds + " seconds (" + (durationSeconds / 60) + " minutes)");
        System.out.println("   Sample Interval: " + intervalSeconds + " seconds");
        System.out.println("   Expected Samples: " + (durationSeconds / intervalSeconds));
        System.out.println("   Start Time: " + startTime.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        System.out.println("   Output File: " + outputFile);
        System.out.println();
        
        // Performance recommendations
        if (!metricsCollector.isJvmOptimallyConfigured()) {
            System.out.println("⚠️  Warning: JVM may not be optimally configured.");
            System.out.println("   Consider reviewing heap size and GC settings.");
            System.out.println();
        }
    }
    
    /**
     * Display information about current sample.
     * Shows progress bar and key metrics.
     * 
     * @param currentSample Current sample number
     * @param totalSamples Total samples to collect
     * @param metrics Latest metrics
     */
    private void displaySampleInfo(int currentSample, int totalSamples, JVMMetrics metrics) {
        // Calculate progress
        int progressPercent = (currentSample * 100) / totalSamples;
        
        // Create progress bar
        int barLength = 40;
        int filledLength = (currentSample * barLength) / totalSamples;
        String progressBar = "█".repeat(filledLength) + "░".repeat(barLength - filledLength);
        
        // Format time remaining
        int remainingSeconds = (totalSamples - currentSample) * intervalSeconds;
        String timeRemaining = formatDuration(remainingSeconds);
        
        // Display progress line (overwrites previous line)
        System.out.print(String.format("\r[%s] %d%% | Sample %d/%d | ETA: %s | Heap: %.1f%% | CPU: %.1f%% | Threads: %d | GC: %d   ",
            progressBar,
            progressPercent,
            currentSample,
            totalSamples,
            timeRemaining,
            metrics.getHeapUsagePercent(),
            metrics.getCpuUsage(),
            metrics.getThreadCount(),
            metrics.getGcCount()
        ));
        
        // Flush output to ensure it's displayed immediately
        System.out.flush();
        
        // Log detailed metrics
        logger.debug("Sample {}: {}", currentSample, metrics);
        
        // Check for warnings
        if (metrics.getHeapUsagePercent() > 90) {
            System.out.println("\n⚠️  WARNING: Heap usage is very high (>90%)!");
        }
        
        if (gcAnalyzer.detectMemoryLeak()) {
            System.out.println("\n⚠️  CRITICAL: Potential memory leak detected!");
        }
    }
    
    /**
     * Format duration in seconds to human-readable string.
     * 
     * @param seconds Duration in seconds
     * @return Formatted string (e.g., "2m 30s")
     */
    private String formatDuration(int seconds) {
        int minutes = seconds / 60;
        int secs = seconds % 60;
        
        if (minutes > 0) {
            return String.format("%dm %ds", minutes, secs);
        } else {
            return String.format("%ds", secs);
        }
    }
    
    /**
     * Generate final report and display summary.
     */
    private void generateFinalReport() {
        try {
            System.out.println("\n📊 Generating performance report...");
            
            // Create report generator
            ReportGenerator reportGen = new ReportGenerator(metricsHistory, gcAnalyzer);
            
            // Generate HTML report
            reportGen.generateHtmlReport(outputFile);
            
            System.out.println("✅ Report generated: " + outputFile);
            System.out.println();
            
            // Display summary statistics
            displaySummary();
            
            // Display GC analysis
            System.out.println(gcAnalyzer.generateAnalysisReport());
            
        } catch (Exception e) {
            logger.error("Error generating report", e);
            System.err.println("❌ Error generating report: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Display summary statistics of monitoring session.
     */
    private void displaySummary() {
        if (metricsHistory.isEmpty()) {
            System.out.println("No data collected.");
            return;
        }
        
        // Calculate statistics
        double avgHeapUsage = metricsHistory.stream()
            .mapToDouble(JVMMetrics::getHeapUsagePercent)
            .average()
            .orElse(0.0);
        
        double maxHeapUsage = metricsHistory.stream()
            .mapToDouble(JVMMetrics::getHeapUsagePercent)
            .max()
            .orElse(0.0);
        
        double avgCpu = metricsHistory.stream()
            .mapToDouble(JVMMetrics::getCpuUsage)
            .average()
            .orElse(0.0);
        
        double maxCpu = metricsHistory.stream()
            .mapToDouble(JVMMetrics::getCpuUsage)
            .max()
            .orElse(0.0);
        
        int avgThreads = (int) metricsHistory.stream()
            .mapToInt(JVMMetrics::getThreadCount)
            .average()
            .orElse(0.0);
        
        JVMMetrics lastMetric = metricsHistory.get(metricsHistory.size() - 1);
        
        System.out.println("┌─────────────────────────────────────────────────────────────┐");
        System.out.println("│                    MONITORING SUMMARY                       │");
        System.out.println("└─────────────────────────────────────────────────────────────┘");
        System.out.println();
        System.out.println("📈 Performance Statistics:");
        System.out.println(String.format("   Samples Collected: %d", metricsHistory.size()));
        System.out.println(String.format("   Monitoring Duration: %s", 
            formatDuration((int) Duration.between(startTime, LocalDateTime.now()).getSeconds())));
        System.out.println();
        System.out.println("💾 Memory:");
        System.out.println(String.format("   Average Heap Usage: %.1f%%", avgHeapUsage));
        System.out.println(String.format("   Maximum Heap Usage: %.1f%%", maxHeapUsage));
        System.out.println(String.format("   Final Heap: %.2f MB / %.2f MB", 
            JVMMetrics.bytesToMB(lastMetric.getHeapUsed()),
            JVMMetrics.bytesToMB(lastMetric.getHeapMax())));
        System.out.println();
        System.out.println("🖥️  CPU:");
        System.out.println(String.format("   Average CPU Usage: %.1f%%", avgCpu));
        System.out.println(String.format("   Maximum CPU Usage: %.1f%%", maxCpu));
        System.out.println();
        System.out.println("🧵 Threads:");
        System.out.println(String.format("   Average Thread Count: %d", avgThreads));
        System.out.println(String.format("   Peak Thread Count: %d", lastMetric.getPeakThreadCount()));
        System.out.println();
        System.out.println("🗑️  Garbage Collection:");
        System.out.println(String.format("   Total GC Events: %d", gcAnalyzer.getTotalGcEvents()));
        System.out.println(String.format("   Total Collections: %d", lastMetric.getGcCount()));
        System.out.println(String.format("   Average GC Pause: %.2f ms", gcAnalyzer.getAverageGcPauseTime()));
        System.out.println(String.format("   Max GC Pause: %d ms", gcAnalyzer.getMaxGcPauseTime()));
        System.out.println(String.format("   GC Frequency: %.2f collections/minute", gcAnalyzer.getGcFrequency()));
        System.out.println();
    }
    
    /**
     * Setup shutdown hook for graceful termination.
     * This ensures report is generated even if user presses Ctrl+C.
     */
    private void setupShutdownHook() {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (isRunning) {
                System.out.println("\n\n⚠️  Shutdown signal received. Finalizing report...");
                isRunning = false;
                
                try {
                    if (!metricsHistory.isEmpty()) {
                        generateFinalReport();
                    }
                } catch (Exception e) {
                    logger.error("Error during shutdown", e);
                }
            }
        }));
    }
    
    /**
     * Stop monitoring (can be called externally).
     */
    public void stop() {
        isRunning = false;
        logger.info("CLI monitoring stopped");
    }
    
    /**
     * Check if monitoring is currently running.
     */
    public boolean isRunning() {
        return isRunning;
    }
    
    /**
     * Get collected metrics history.
     */
    public List<JVMMetrics> getMetricsHistory() {
        return new ArrayList<>(metricsHistory);
    }
}
