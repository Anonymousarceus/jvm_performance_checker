package com.jvminsights.gui;

import com.jvminsights.analyzer.GarbageCollectionAnalyzer;
import com.jvminsights.collector.JMXMetricsCollector;
import com.jvminsights.model.GCEvent;
import com.jvminsights.model.JVMMetrics;
import com.jvminsights.report.ReportGenerator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * PerformanceMonitorGUI - Main graphical user interface for the JVM Performance Profiler.
 * 
 * This is the centerpiece of our monitoring system - a professional Swing-based dashboard
 * that provides real-time visualization of JVM performance metrics.
 * 
 * Key Features:
 * - Real-time charts showing memory, CPU, threads, and GC metrics over time
 * - Live metrics display panel showing current values
 * - GC event log with severity indicators
 * - Control panel for starting/stopping monitoring and generating reports
 * - Alert panel for warnings and recommendations
 * 
 * Architecture:
 * - Uses Swing for the GUI framework (lightweight, built-in)
 * - JFreeChart for creating professional-looking charts
 * - Timer-based updates for real-time monitoring
 * - Thread-safe data collection and display
 * 
 * @author JVM Insights Team
 * @version 1.0.0
 */
public class PerformanceMonitorGUI extends JFrame {
    
    private static final Logger logger = LogManager.getLogger(PerformanceMonitorGUI.class);
    
    // ========== CORE COMPONENTS ==========
    private final JMXMetricsCollector metricsCollector;
    private final GarbageCollectionAnalyzer gcAnalyzer;
    
    // ========== DATA STORAGE ==========
    private final List<JVMMetrics> metricsHistory = new ArrayList<>();
    private LocalDateTime monitoringStartTime;
    
    // ========== CHART DATA SERIES ==========
    // XYSeries stores time-series data for charts (X = time, Y = value)
    private final XYSeries heapUsedSeries = new XYSeries("Heap Used");
    private final XYSeries heapMaxSeries = new XYSeries("Heap Max");
    private final XYSeries threadCountSeries = new XYSeries("Thread Count");
    private final XYSeries cpuUsageSeries = new XYSeries("CPU Usage %");
    private final XYSeries gcCountSeries = new XYSeries("GC Count");
    private final XYSeries gcTimeSeries = new XYSeries("GC Time (ms)");
    
    // ========== UI COMPONENTS ==========
    private JLabel statusLabel;
    private JLabel uptimeLabel;
    private JLabel heapLabel;
    private JLabel threadsLabel;
    private JLabel cpuLabel;
    private JLabel gcLabel;
    private JTextArea gcEventsArea;
    private JTextArea alertsArea;
    private JButton startButton;
    private JButton stopButton;
    private JButton reportButton;
    
    // ========== MONITORING STATE ==========
    private Timer monitoringTimer;
    private boolean isMonitoring = false;
    private int dataPointCounter = 0; // X-axis counter for charts
    
    // Update interval in milliseconds (5 seconds)
    private static final int UPDATE_INTERVAL = 5000;
    
    // Maximum data points to keep in charts (to prevent memory issues)
    private static final int MAX_DATA_POINTS = 100;
    
    /**
     * Constructor - Builds the entire GUI and initializes monitoring components.
     */
    public PerformanceMonitorGUI() {
        // Initialize monitoring components
        this.metricsCollector = new JMXMetricsCollector();
        this.gcAnalyzer = new GarbageCollectionAnalyzer();
        this.monitoringStartTime = LocalDateTime.now();
        
        // Setup the main window
        initializeFrame();
        
        // Build all UI components
        buildUI();
        
        // Display the window
        setVisible(true);
        
        logger.info("Performance Monitor GUI initialized");
    }
    
    /**
     * Initialize the main JFrame window settings.
     */
    private void initializeFrame() {
        setTitle("JVM Performance Profiler & Monitor v1.0.0");
        setSize(1400, 900);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center on screen
        
        // Set application icon (if available)
        try {
            // You can add an icon image here
            // setIconImage(ImageIO.read(new File("icon.png")));
        } catch (Exception e) {
            // Icon not critical, ignore if not found
        }
        
        // Handle window closing
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                stopMonitoring();
                logger.info("Application closing...");
            }
        });
    }
    
    /**
     * Build the complete user interface.
     * Layout structure:
     * - Top: Header with title and status
     * - Center: Tabbed pane with charts and metrics
     * - Right: Live metrics panel
     * - Bottom: Control panel with buttons
     */
    private void buildUI() {
        // Set overall layout
        setLayout(new BorderLayout(10, 10));
        
        // Add components
        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);
        add(createMetricsPanel(), BorderLayout.EAST);
        add(createControlPanel(), BorderLayout.SOUTH);
    }
    
    /**
     * Create the header panel with title and logo.
     */
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.setBackground(new Color(41, 128, 185)); // Professional blue
        
        // Title label
        JLabel titleLabel = new JLabel("JVM Performance Profiler & Monitor");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        panel.add(titleLabel, BorderLayout.WEST);
        
        // Status label
        statusLabel = new JLabel("⚫ Stopped");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 16));
        statusLabel.setForeground(Color.WHITE);
        panel.add(statusLabel, BorderLayout.EAST);
        
        return panel;
    }
    
    /**
     * Create the main panel with tabbed charts and logs.
     */
    private JPanel createMainPanel() {
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.PLAIN, 12));
        
        // Tab 1: Memory Chart
        tabbedPane.addTab("📊 Memory", createMemoryChartPanel());
        
        // Tab 2: Threads & CPU Chart
        tabbedPane.addTab("📈 Threads & CPU", createThreadsCpuChartPanel());
        
        // Tab 3: Garbage Collection Chart
        tabbedPane.addTab("🗑️ Garbage Collection", createGcChartPanel());
        
        // Tab 4: GC Events Log
        tabbedPane.addTab("📝 GC Events Log", createGcEventsPanel());
        
        // Tab 5: Alerts & Recommendations
        tabbedPane.addTab("⚠️ Alerts", createAlertsPanel());
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        
        return mainPanel;
    }
    
    /**
     * Create memory usage chart panel.
     * Shows heap used vs heap max over time.
     */
    private JPanel createMemoryChartPanel() {
        // Create dataset
        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(heapUsedSeries);
        dataset.addSeries(heapMaxSeries);
        
        // Create chart
        JFreeChart chart = ChartFactory.createXYLineChart(
            "Heap Memory Usage Over Time",
            "Time (samples)",
            "Memory (MB)",
            dataset,
            PlotOrientation.VERTICAL,
            true,  // Show legend
            true,  // Show tooltips
            false  // No URLs
        );
        
        // Customize chart appearance
        customizeChart(chart);
        
        // Set line colors
        XYPlot plot = chart.getXYPlot();
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer();
        renderer.setSeriesPaint(0, new Color(231, 76, 60));  // Red for used
        renderer.setSeriesPaint(1, new Color(52, 152, 219)); // Blue for max
        renderer.setSeriesStroke(0, new BasicStroke(2.0f));
        renderer.setSeriesStroke(1, new BasicStroke(2.0f));
        plot.setRenderer(renderer);
        
        // Create panel
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(800, 400));
        
        return chartPanel;
    }
    
    /**
     * Create threads and CPU usage chart panel.
     */
    private JPanel createThreadsCpuChartPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1));
        
        // Threads chart
        XYSeriesCollection threadsDataset = new XYSeriesCollection();
        threadsDataset.addSeries(threadCountSeries);
        
        JFreeChart threadsChart = ChartFactory.createXYLineChart(
            "Thread Count Over Time",
            "Time (samples)",
            "Thread Count",
            threadsDataset,
            PlotOrientation.VERTICAL,
            true, true, false
        );
        customizeChart(threadsChart);
        
        // CPU chart
        XYSeriesCollection cpuDataset = new XYSeriesCollection();
        cpuDataset.addSeries(cpuUsageSeries);
        
        JFreeChart cpuChart = ChartFactory.createXYLineChart(
            "CPU Usage Over Time",
            "Time (samples)",
            "CPU Usage (%)",
            cpuDataset,
            PlotOrientation.VERTICAL,
            true, true, false
        );
        customizeChart(cpuChart);
        
        panel.add(new ChartPanel(threadsChart));
        panel.add(new ChartPanel(cpuChart));
        
        return panel;
    }
    
    /**
     * Create garbage collection metrics chart panel.
     */
    private JPanel createGcChartPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1));
        
        // GC Count chart
        XYSeriesCollection gcCountDataset = new XYSeriesCollection();
        gcCountDataset.addSeries(gcCountSeries);
        
        JFreeChart gcCountChart = ChartFactory.createXYLineChart(
            "Garbage Collection Count",
            "Time (samples)",
            "Total GC Count",
            gcCountDataset,
            PlotOrientation.VERTICAL,
            true, true, false
        );
        customizeChart(gcCountChart);
        
        // GC Time chart
        XYSeriesCollection gcTimeDataset = new XYSeriesCollection();
        gcTimeDataset.addSeries(gcTimeSeries);
        
        JFreeChart gcTimeChart = ChartFactory.createXYLineChart(
            "Garbage Collection Time",
            "Time (samples)",
            "Cumulative GC Time (ms)",
            gcTimeDataset,
            PlotOrientation.VERTICAL,
            true, true, false
        );
        customizeChart(gcTimeChart);
        
        panel.add(new ChartPanel(gcCountChart));
        panel.add(new ChartPanel(gcTimeChart));
        
        return panel;
    }
    
    /**
     * Create GC events log panel.
     */
    private JPanel createGcEventsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        gcEventsArea = new JTextArea();
        gcEventsArea.setEditable(false);
        gcEventsArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        gcEventsArea.setBackground(Color.BLACK);
        gcEventsArea.setForeground(Color.GREEN);
        
        JScrollPane scrollPane = new JScrollPane(gcEventsArea);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * Create alerts and recommendations panel.
     */
    private JPanel createAlertsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        alertsArea = new JTextArea();
        alertsArea.setEditable(false);
        alertsArea.setFont(new Font("Arial", Font.PLAIN, 13));
        alertsArea.setLineWrap(true);
        alertsArea.setWrapStyleWord(true);
        
        JScrollPane scrollPane = new JScrollPane(alertsArea);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * Create live metrics display panel on the right side.
     */
    private JPanel createMetricsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new TitledBorder("Live Metrics"));
        panel.setPreferredSize(new Dimension(250, 0));
        panel.setBackground(new Color(236, 240, 241));
        
        // Uptime
        uptimeLabel = createMetricLabel("⏱️ Uptime: 00:00:00");
        panel.add(uptimeLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Heap
        heapLabel = createMetricLabel("💾 Heap: 0 MB / 0 MB");
        panel.add(heapLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Threads
        threadsLabel = createMetricLabel("🧵 Threads: 0");
        panel.add(threadsLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // CPU
        cpuLabel = createMetricLabel("🖥️ CPU: 0.0%");
        panel.add(cpuLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // GC
        gcLabel = createMetricLabel("🗑️ GC: 0 collections");
        panel.add(gcLabel);
        
        return panel;
    }
    
    /**
     * Create a formatted metric label.
     */
    private JLabel createMetricLabel(String text) {
        JLabel label = new JLabel("<html>" + text + "</html>");
        label.setFont(new Font("Arial", Font.PLAIN, 13));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setBorder(new EmptyBorder(5, 10, 5, 10));
        return label;
    }
    
    /**
     * Create control panel with buttons.
     */
    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panel.setBackground(new Color(236, 240, 241));
        
        // Start button
        startButton = new JButton("▶️ Start Monitoring");
        startButton.setFont(new Font("Arial", Font.BOLD, 14));
        startButton.setPreferredSize(new Dimension(180, 40));
        startButton.setBackground(new Color(46, 204, 113));
        startButton.setForeground(Color.WHITE);
        startButton.setFocusPainted(false);
        startButton.addActionListener(e -> startMonitoring());
        
        // Stop button
        stopButton = new JButton("⏸️ Stop Monitoring");
        stopButton.setFont(new Font("Arial", Font.BOLD, 14));
        stopButton.setPreferredSize(new Dimension(180, 40));
        stopButton.setBackground(new Color(231, 76, 60));
        stopButton.setForeground(Color.WHITE);
        stopButton.setFocusPainted(false);
        stopButton.setEnabled(false);
        stopButton.addActionListener(e -> stopMonitoring());
        
        // Generate Report button
        reportButton = new JButton("📄 Generate Report");
        reportButton.setFont(new Font("Arial", Font.BOLD, 14));
        reportButton.setPreferredSize(new Dimension(180, 40));
        reportButton.setBackground(new Color(52, 152, 219));
        reportButton.setForeground(Color.WHITE);
        reportButton.setFocusPainted(false);
        reportButton.addActionListener(e -> generateReport());
        
        // Clear button
        JButton clearButton = new JButton("🗑️ Clear Data");
        clearButton.setFont(new Font("Arial", Font.BOLD, 14));
        clearButton.setPreferredSize(new Dimension(180, 40));
        clearButton.setBackground(new Color(149, 165, 166));
        clearButton.setForeground(Color.WHITE);
        clearButton.setFocusPainted(false);
        clearButton.addActionListener(e -> clearData());
        
        panel.add(startButton);
        panel.add(stopButton);
        panel.add(reportButton);
        panel.add(clearButton);
        
        return panel;
    }
    
    /**
     * Customize chart appearance for professional look.
     */
    private void customizeChart(JFreeChart chart) {
        chart.setBackgroundPaint(Color.WHITE);
        XYPlot plot = chart.getXYPlot();
        plot.setBackgroundPaint(new Color(245, 245, 245));
        plot.setDomainGridlinePaint(Color.LIGHT_GRAY);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
    }
    
    /**
     * Start monitoring - begins collecting metrics at regular intervals.
     */
    private void startMonitoring() {
        if (isMonitoring) return;
        
        isMonitoring = true;
        monitoringStartTime = LocalDateTime.now();
        dataPointCounter = 0;
        
        // Update UI
        statusLabel.setText("🟢 Monitoring");
        statusLabel.setForeground(Color.GREEN);
        startButton.setEnabled(false);
        stopButton.setEnabled(true);
        
        logger.info("Monitoring started");
        
        // Create and start timer for periodic updates
        monitoringTimer = new Timer(UPDATE_INTERVAL, e -> updateMetrics());
        monitoringTimer.start();
        
        // Collect first sample immediately
        updateMetrics();
    }
    
    /**
     * Stop monitoring.
     */
    private void stopMonitoring() {
        if (!isMonitoring) return;
        
        isMonitoring = false;
        
        if (monitoringTimer != null) {
            monitoringTimer.stop();
        }
        
        // Update UI
        statusLabel.setText("⚫ Stopped");
        statusLabel.setForeground(Color.WHITE);
        startButton.setEnabled(true);
        stopButton.setEnabled(false);
        
        logger.info("Monitoring stopped");
    }
    
    /**
     * Update metrics - collect current JVM stats and update UI.
     * This is called periodically by the timer.
     */
    private void updateMetrics() {
        try {
            // Collect current metrics
            JVMMetrics metrics = metricsCollector.collectMetrics();
            metricsHistory.add(metrics);
            
            // Analyze GC
            gcAnalyzer.analyzeGarbageCollection(metrics);
            
            // Update charts
            updateCharts(metrics);
            
            // Update live metrics display
            updateLiveMetrics(metrics);
            
            // Update GC events log
            updateGcEventsLog();
            
            // Update alerts
            updateAlerts();
            
            // Increment data point counter
            dataPointCounter++;
            
            // Limit data points to prevent memory issues
            if (dataPointCounter > MAX_DATA_POINTS) {
                removeOldestDataPoint();
            }
            
        } catch (Exception e) {
            logger.error("Error updating metrics", e);
        }
    }
    
    /**
     * Update all chart data series with latest metrics.
     */
    private void updateCharts(JVMMetrics metrics) {
        // Memory chart
        heapUsedSeries.add(dataPointCounter, JVMMetrics.bytesToMB(metrics.getHeapUsed()));
        heapMaxSeries.add(dataPointCounter, JVMMetrics.bytesToMB(metrics.getHeapMax()));
        
        // Threads chart
        threadCountSeries.add(dataPointCounter, metrics.getThreadCount());
        
        // CPU chart
        cpuUsageSeries.add(dataPointCounter, metrics.getCpuUsage());
        
        // GC charts
        gcCountSeries.add(dataPointCounter, metrics.getGcCount());
        gcTimeSeries.add(dataPointCounter, metrics.getGcTime());
    }
    
    /**
     * Update live metrics display panel.
     */
    private void updateLiveMetrics(JVMMetrics metrics) {
        // Calculate uptime
        Duration uptime = Duration.between(monitoringStartTime, LocalDateTime.now());
        String uptimeStr = String.format("%02d:%02d:%02d", 
            uptime.toHours(), 
            uptime.toMinutesPart(), 
            uptime.toSecondsPart());
        
        uptimeLabel.setText(String.format("<html>⏱️ <b>Uptime:</b> %s</html>", uptimeStr));
        
        heapLabel.setText(String.format(
            "<html>💾 <b>Heap:</b> %.1f MB / %.1f MB<br>&nbsp;&nbsp;&nbsp;&nbsp;(%.1f%% used)</html>",
            JVMMetrics.bytesToMB(metrics.getHeapUsed()),
            JVMMetrics.bytesToMB(metrics.getHeapMax()),
            metrics.getHeapUsagePercent()
        ));
        
        threadsLabel.setText(String.format(
            "<html>🧵 <b>Threads:</b> %d<br>&nbsp;&nbsp;&nbsp;&nbsp;(Peak: %d)</html>",
            metrics.getThreadCount(),
            metrics.getPeakThreadCount()
        ));
        
        cpuLabel.setText(String.format(
            "<html>🖥️ <b>CPU:</b> %.1f%%</html>",
            metrics.getCpuUsage()
        ));
        
        gcLabel.setText(String.format(
            "<html>🗑️ <b>GC:</b> %d collections<br>&nbsp;&nbsp;&nbsp;&nbsp;(%.1f ms avg)</html>",
            metrics.getGcCount(),
            metrics.getAverageGcTime()
        ));
    }
    
    /**
     * Update GC events log.
     */
    private void updateGcEventsLog() {
        List<GCEvent> events = gcAnalyzer.getAllGcEvents();
        
        // Only show recent events (last 20)
        int startIndex = Math.max(0, events.size() - 20);
        
        StringBuilder log = new StringBuilder();
        log.append("=== GARBAGE COLLECTION EVENTS ===\n\n");
        
        for (int i = startIndex; i < events.size(); i++) {
            GCEvent event = events.get(i);
            log.append(event.toString()).append("\n");
        }
        
        gcEventsArea.setText(log.toString());
        gcEventsArea.setCaretPosition(gcEventsArea.getDocument().getLength());
    }
    
    /**
     * Update alerts panel with recommendations.
     */
    private void updateAlerts() {
        List<String> recommendations = gcAnalyzer.generateRecommendations();
        
        StringBuilder alerts = new StringBuilder();
        alerts.append("=== PERFORMANCE ALERTS & RECOMMENDATIONS ===\n\n");
        
        for (String recommendation : recommendations) {
            alerts.append(recommendation).append("\n\n");
        }
        
        alertsArea.setText(alerts.toString());
    }
    
    /**
     * Remove oldest data point from charts to prevent memory issues.
     */
    private void removeOldestDataPoint() {
        if (heapUsedSeries.getItemCount() > 0) heapUsedSeries.remove(0);
        if (heapMaxSeries.getItemCount() > 0) heapMaxSeries.remove(0);
        if (threadCountSeries.getItemCount() > 0) threadCountSeries.remove(0);
        if (cpuUsageSeries.getItemCount() > 0) cpuUsageSeries.remove(0);
        if (gcCountSeries.getItemCount() > 0) gcCountSeries.remove(0);
        if (gcTimeSeries.getItemCount() > 0) gcTimeSeries.remove(0);
    }
    
    /**
     * Generate and save performance report.
     */
    private void generateReport() {
        try {
            // Stop monitoring temporarily
            boolean wasMonitoring = isMonitoring;
            if (wasMonitoring) {
                stopMonitoring();
            }
            
            // Create report generator
            ReportGenerator reportGen = new ReportGenerator(metricsHistory, gcAnalyzer);
            
            // Ask user for save location
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Save Report");
            fileChooser.setSelectedFile(new File("jvm-performance-report.html"));
            
            int result = fileChooser.showSaveDialog(this);
            
            if (result == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();
                reportGen.generateHtmlReport(file.getAbsolutePath());
                
                JOptionPane.showMessageDialog(this,
                    "Report generated successfully!\n" + file.getAbsolutePath(),
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
                
                logger.info("Report generated: {}", file.getAbsolutePath());
            }
            
            // Resume monitoring if it was running
            if (wasMonitoring) {
                startMonitoring();
            }
            
        } catch (Exception e) {
            logger.error("Error generating report", e);
            JOptionPane.showMessageDialog(this,
                "Error generating report: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Clear all collected data and reset charts.
     */
    private void clearData() {
        int choice = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to clear all data?",
            "Confirm Clear",
            JOptionPane.YES_NO_OPTION);
        
        if (choice == JOptionPane.YES_OPTION) {
            metricsHistory.clear();
            gcAnalyzer.reset();
            
            heapUsedSeries.clear();
            heapMaxSeries.clear();
            threadCountSeries.clear();
            cpuUsageSeries.clear();
            gcCountSeries.clear();
            gcTimeSeries.clear();
            
            dataPointCounter = 0;
            
            gcEventsArea.setText("");
            alertsArea.setText("");
            
            logger.info("Data cleared");
        }
    }
    
    /**
     * Main method to launch the GUI.
     */
    public static void main(String[] args) {
        // Set look and feel to system default for better appearance
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            logger.warn("Could not set system look and feel", e);
        }
        
        // Launch GUI on Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            new PerformanceMonitorGUI();
        });
    }
}
