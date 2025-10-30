package com.jvminsights.report;

import com.jvminsights.analyzer.GarbageCollectionAnalyzer;
import com.jvminsights.model.GCEvent;
import com.jvminsights.model.JVMMetrics;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * ReportGenerator - Generates comprehensive performance reports in HTML and PDF formats.
 * 
 * This class creates professional-looking reports that include:
 * - Executive summary with key metrics
 * - Detailed performance statistics
 * - Charts and visualizations
 * - GC analysis and recommendations
 * - Historical data tables
 * 
 * Report Contents:
 * 1. Overview: High-level summary of monitoring session
 * 2. Memory Analysis: Heap usage trends and patterns
 * 3. GC Analysis: Garbage collection performance and issues
 * 4. Thread Analysis: Thread count and patterns
 * 5. Recommendations: Actionable suggestions for improvement
 * 
 * @author JVM Insights Team
 * @version 1.0.0
 */
public class ReportGenerator {
    
    private static final Logger logger = LogManager.getLogger(ReportGenerator.class);
    
    private final List<JVMMetrics> metricsHistory;
    private final GarbageCollectionAnalyzer gcAnalyzer;
    
    private static final DateTimeFormatter DATE_FORMATTER = 
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    /**
     * Constructor - Initializes report generator with collected data.
     * 
     * @param metricsHistory List of all collected JVM metrics snapshots
     * @param gcAnalyzer GC analyzer with analysis results
     */
    public ReportGenerator(List<JVMMetrics> metricsHistory, 
                          GarbageCollectionAnalyzer gcAnalyzer) {
        this.metricsHistory = metricsHistory;
        this.gcAnalyzer = gcAnalyzer;
    }
    
    /**
     * Generate an HTML report with all performance data.
     * HTML is chosen for its:
     * - Easy viewing in any browser
     * - Support for interactive charts
     * - Rich formatting capabilities
     * - Simple generation without external libraries
     * 
     * @param outputPath Path where the HTML report will be saved
     * @throws IOException If file writing fails
     */
    public void generateHtmlReport(String outputPath) throws IOException {
        logger.info("Generating HTML report: {}", outputPath);
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(outputPath))) {
            // Write HTML structure
            writeHtmlHeader(writer);
            writeExecutiveSummary(writer);
            writeMemoryAnalysis(writer);
            writeGcAnalysis(writer);
            writeThreadAnalysis(writer);
            writeRecommendations(writer);
            writeDetailedMetrics(writer);
            writeHtmlFooter(writer);
        }
        
        logger.info("HTML report generated successfully");
    }
    
    /**
     * Write HTML header with styles and title.
     */
    private void writeHtmlHeader(PrintWriter writer) {
        writer.println("<!DOCTYPE html>");
        writer.println("<html lang='en'>");
        writer.println("<head>");
        writer.println("    <meta charset='UTF-8'>");
        writer.println("    <meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        writer.println("    <title>JVM Performance Report</title>");
        writer.println("    <style>");
        writer.println("        * { margin: 0; padding: 0; box-sizing: border-box; }");
        writer.println("        body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background: #ecf0f1; padding: 20px; }");
        writer.println("        .container { max-width: 1200px; margin: 0 auto; background: white; padding: 40px; box-shadow: 0 0 20px rgba(0,0,0,0.1); }");
        writer.println("        h1 { color: #2c3e50; border-bottom: 4px solid #3498db; padding-bottom: 10px; margin-bottom: 30px; }");
        writer.println("        h2 { color: #34495e; margin-top: 40px; margin-bottom: 20px; border-left: 5px solid #3498db; padding-left: 15px; }");
        writer.println("        h3 { color: #7f8c8d; margin-top: 20px; margin-bottom: 10px; }");
        writer.println("        .metric-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(250px, 1fr)); gap: 20px; margin: 20px 0; }");
        writer.println("        .metric-card { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 20px; border-radius: 10px; box-shadow: 0 4px 6px rgba(0,0,0,0.1); }");
        writer.println("        .metric-card.success { background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%); }");
        writer.println("        .metric-card.warning { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }");
        writer.println("        .metric-card.info { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }");
        writer.println("        .metric-label { font-size: 14px; opacity: 0.9; margin-bottom: 5px; }");
        writer.println("        .metric-value { font-size: 32px; font-weight: bold; }");
        writer.println("        .metric-unit { font-size: 16px; opacity: 0.8; }");
        writer.println("        table { width: 100%; border-collapse: collapse; margin: 20px 0; }");
        writer.println("        th, td { padding: 12px; text-align: left; border-bottom: 1px solid #ddd; }");
        writer.println("        th { background: #3498db; color: white; }");
        writer.println("        tr:hover { background: #f5f5f5; }");
        writer.println("        .alert { padding: 15px; margin: 10px 0; border-radius: 5px; border-left: 5px solid; }");
        writer.println("        .alert.critical { background: #ffe5e5; border-color: #e74c3c; color: #c0392b; }");
        writer.println("        .alert.warning { background: #fff3cd; border-color: #f39c12; color: #856404; }");
        writer.println("        .alert.success { background: #d4edda; border-color: #27ae60; color: #155724; }");
        writer.println("        .alert.info { background: #d1ecf1; border-color: #3498db; color: #0c5460; }");
        writer.println("        .footer { text-align: center; margin-top: 50px; padding-top: 20px; border-top: 2px solid #ecf0f1; color: #7f8c8d; }");
        writer.println("        .timestamp { color: #95a5a6; font-size: 14px; }");
        writer.println("    </style>");
        writer.println("</head>");
        writer.println("<body>");
        writer.println("    <div class='container'>");
        writer.println("        <h1>🎯 JVM Performance Report</h1>");
        writer.println("        <p class='timestamp'>Generated: " + LocalDateTime.now().format(DATE_FORMATTER) + "</p>");
    }
    
    /**
     * Write executive summary section.
     */
    private void writeExecutiveSummary(PrintWriter writer) {
        if (metricsHistory.isEmpty()) {
            writer.println("        <h2>📊 Executive Summary</h2>");
            writer.println("        <p>No data collected yet.</p>");
            return;
        }
        
        // Calculate summary statistics
        JVMMetrics firstMetric = metricsHistory.get(0);
        JVMMetrics lastMetric = metricsHistory.get(metricsHistory.size() - 1);
        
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
        
        int avgThreads = (int) metricsHistory.stream()
            .mapToInt(JVMMetrics::getThreadCount)
            .average()
            .orElse(0.0);
        
        long totalGc = lastMetric.getGcCount();
        
        writer.println("        <h2>📊 Executive Summary</h2>");
        writer.println("        <div class='metric-grid'>");
        
        // Total samples
        writer.println("            <div class='metric-card info'>");
        writer.println("                <div class='metric-label'>Total Samples</div>");
        writer.println("                <div class='metric-value'>" + metricsHistory.size() + "</div>");
        writer.println("                <div class='metric-unit'>metrics collected</div>");
        writer.println("            </div>");
        
        // Average heap usage
        String heapClass = avgHeapUsage > 80 ? "warning" : "success";
        writer.println("            <div class='metric-card " + heapClass + "'>");
        writer.println("                <div class='metric-label'>Avg Heap Usage</div>");
        writer.println("                <div class='metric-value'>" + String.format("%.1f", avgHeapUsage) + "<span class='metric-unit'>%</span></div>");
        writer.println("                <div class='metric-unit'>Max: " + String.format("%.1f%%", maxHeapUsage) + "</div>");
        writer.println("            </div>");
        
        // Average CPU
        String cpuClass = avgCpu > 70 ? "warning" : "success";
        writer.println("            <div class='metric-card " + cpuClass + "'>");
        writer.println("                <div class='metric-label'>Avg CPU Usage</div>");
        writer.println("                <div class='metric-value'>" + String.format("%.1f", avgCpu) + "<span class='metric-unit'>%</span></div>");
        writer.println("            </div>");
        
        // Average threads
        writer.println("            <div class='metric-card info'>");
        writer.println("                <div class='metric-label'>Avg Threads</div>");
        writer.println("                <div class='metric-value'>" + avgThreads + "</div>");
        writer.println("                <div class='metric-unit'>Peak: " + lastMetric.getPeakThreadCount() + "</div>");
        writer.println("            </div>");
        
        // Total GC collections
        writer.println("            <div class='metric-card'>");
        writer.println("                <div class='metric-label'>GC Collections</div>");
        writer.println("                <div class='metric-value'>" + totalGc + "</div>");
        writer.println("                <div class='metric-unit'>Avg time: " + String.format("%.1fms", lastMetric.getAverageGcTime()) + "</div>");
        writer.println("            </div>");
        
        // GC events tracked
        writer.println("            <div class='metric-card'>");
        writer.println("                <div class='metric-label'>GC Events Tracked</div>");
        writer.println("                <div class='metric-value'>" + gcAnalyzer.getTotalGcEvents() + "</div>");
        writer.println("                <div class='metric-unit'>events analyzed</div>");
        writer.println("            </div>");
        
        writer.println("        </div>");
    }
    
    /**
     * Write memory analysis section.
     */
    private void writeMemoryAnalysis(PrintWriter writer) {
        writer.println("        <h2>💾 Memory Analysis</h2>");
        
        if (metricsHistory.isEmpty()) {
            writer.println("        <p>No data available.</p>");
            return;
        }
        
        JVMMetrics lastMetric = metricsHistory.get(metricsHistory.size() - 1);
        
        writer.println("        <h3>Current Memory Status</h3>");
        writer.println("        <table>");
        writer.println("            <tr><th>Metric</th><th>Value</th></tr>");
        writer.println("            <tr><td>Heap Used</td><td>" + String.format("%.2f MB", JVMMetrics.bytesToMB(lastMetric.getHeapUsed())) + "</td></tr>");
        writer.println("            <tr><td>Heap Committed</td><td>" + String.format("%.2f MB", JVMMetrics.bytesToMB(lastMetric.getHeapCommitted())) + "</td></tr>");
        writer.println("            <tr><td>Heap Max</td><td>" + String.format("%.2f MB", JVMMetrics.bytesToMB(lastMetric.getHeapMax())) + "</td></tr>");
        writer.println("            <tr><td>Heap Usage</td><td>" + String.format("%.1f%%", lastMetric.getHeapUsagePercent()) + "</td></tr>");
        writer.println("            <tr><td>Non-Heap Used</td><td>" + String.format("%.2f MB", JVMMetrics.bytesToMB(lastMetric.getNonHeapUsed())) + "</td></tr>");
        writer.println("        </table>");
        
        // Memory leak detection
        if (gcAnalyzer.detectMemoryLeak()) {
            writer.println("        <div class='alert critical'>");
            writer.println("            <strong>⚠️ CRITICAL:</strong> Potential memory leak detected! Heap usage remains consistently high after GC.");
            writer.println("        </div>");
        }
    }
    
    /**
     * Write GC analysis section.
     */
    private void writeGcAnalysis(PrintWriter writer) {
        writer.println("        <h2>🗑️ Garbage Collection Analysis</h2>");
        
        writer.println("        <h3>GC Statistics</h3>");
        writer.println("        <table>");
        writer.println("            <tr><th>Metric</th><th>Value</th></tr>");
        writer.println("            <tr><td>Total GC Events</td><td>" + gcAnalyzer.getTotalGcEvents() + "</td></tr>");
        writer.println("            <tr><td>Problematic Events</td><td>" + gcAnalyzer.getProblematicEvents().size() + "</td></tr>");
        writer.println("            <tr><td>Average Pause Time</td><td>" + String.format("%.2f ms", gcAnalyzer.getAverageGcPauseTime()) + "</td></tr>");
        writer.println("            <tr><td>Max Pause Time</td><td>" + gcAnalyzer.getMaxGcPauseTime() + " ms</td></tr>");
        writer.println("            <tr><td>GC Frequency</td><td>" + String.format("%.2f /min", gcAnalyzer.getGcFrequency()) + "</td></tr>");
        writer.println("        </table>");
        
        // Recent GC events
        List<GCEvent> recentEvents = gcAnalyzer.getAllGcEvents();
        if (!recentEvents.isEmpty()) {
            writer.println("        <h3>Recent GC Events</h3>");
            writer.println("        <table>");
            writer.println("            <tr><th>Time</th><th>Collector</th><th>Type</th><th>Pause Time</th><th>Severity</th></tr>");
            
            int startIdx = Math.max(0, recentEvents.size() - 10);
            for (int i = startIdx; i < recentEvents.size(); i++) {
                GCEvent event = recentEvents.get(i);
                writer.println("            <tr>");
                writer.println("                <td>" + event.getTimestamp().format(DATE_FORMATTER) + "</td>");
                writer.println("                <td>" + event.getCollectorName() + "</td>");
                writer.println("                <td>" + event.getGcType() + "</td>");
                writer.println("                <td>" + event.getPauseTime() + " ms</td>");
                writer.println("                <td>" + event.getSeverity() + "</td>");
                writer.println("            </tr>");
            }
            
            writer.println("        </table>");
        }
    }
    
    /**
     * Write thread analysis section.
     */
    private void writeThreadAnalysis(PrintWriter writer) {
        if (metricsHistory.isEmpty()) return;
        
        JVMMetrics lastMetric = metricsHistory.get(metricsHistory.size() - 1);
        
        writer.println("        <h2>🧵 Thread Analysis</h2>");
        writer.println("        <table>");
        writer.println("            <tr><th>Metric</th><th>Value</th></tr>");
        writer.println("            <tr><td>Current Thread Count</td><td>" + lastMetric.getThreadCount() + "</td></tr>");
        writer.println("            <tr><td>Daemon Thread Count</td><td>" + lastMetric.getDaemonThreadCount() + "</td></tr>");
        writer.println("            <tr><td>Peak Thread Count</td><td>" + lastMetric.getPeakThreadCount() + "</td></tr>");
        writer.println("        </table>");
    }
    
    /**
     * Write recommendations section.
     */
    private void writeRecommendations(PrintWriter writer) {
        writer.println("        <h2>💡 Performance Recommendations</h2>");
        
        List<String> recommendations = gcAnalyzer.generateRecommendations();
        
        for (String recommendation : recommendations) {
            String alertClass = "info";
            if (recommendation.contains("CRITICAL")) {
                alertClass = "critical";
            } else if (recommendation.contains("WARNING")) {
                alertClass = "warning";
            } else if (recommendation.contains("GOOD")) {
                alertClass = "success";
            }
            
            writer.println("        <div class='alert " + alertClass + "'>");
            writer.println("            " + recommendation);
            writer.println("        </div>");
        }
    }
    
    /**
     * Write detailed metrics table.
     */
    private void writeDetailedMetrics(PrintWriter writer) {
        writer.println("        <h2>📈 Detailed Metrics History</h2>");
        
        if (metricsHistory.isEmpty()) {
            writer.println("        <p>No data available.</p>");
            return;
        }
        
        writer.println("        <table>");
        writer.println("            <tr>");
        writer.println("                <th>Timestamp</th>");
        writer.println("                <th>Heap Used (MB)</th>");
        writer.println("                <th>Heap %</th>");
        writer.println("                <th>Threads</th>");
        writer.println("                <th>CPU %</th>");
        writer.println("                <th>GC Count</th>");
        writer.println("            </tr>");
        
        // Show only recent entries (last 50)
        int startIdx = Math.max(0, metricsHistory.size() - 50);
        for (int i = startIdx; i < metricsHistory.size(); i++) {
            JVMMetrics metric = metricsHistory.get(i);
            writer.println("            <tr>");
            writer.println("                <td>" + metric.getTimestamp().format(DATE_FORMATTER) + "</td>");
            writer.println("                <td>" + String.format("%.2f", JVMMetrics.bytesToMB(metric.getHeapUsed())) + "</td>");
            writer.println("                <td>" + String.format("%.1f", metric.getHeapUsagePercent()) + "</td>");
            writer.println("                <td>" + metric.getThreadCount() + "</td>");
            writer.println("                <td>" + String.format("%.1f", metric.getCpuUsage()) + "</td>");
            writer.println("                <td>" + metric.getGcCount() + "</td>");
            writer.println("            </tr>");
        }
        
        writer.println("        </table>");
    }
    
    /**
     * Write HTML footer.
     */
    private void writeHtmlFooter(PrintWriter writer) {
        writer.println("        <div class='footer'>");
        writer.println("            <p><strong>JVM Performance Profiler v1.0.0</strong></p>");
        writer.println("            <p>Built for comprehensive Java performance analysis and monitoring</p>");
        writer.println("            <p>&copy; 2024 JVM Insights Team</p>");
        writer.println("        </div>");
        writer.println("    </div>");
        writer.println("</body>");
        writer.println("</html>");
    }
}
