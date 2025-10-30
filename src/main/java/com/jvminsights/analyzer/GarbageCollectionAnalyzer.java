package com.jvminsights.analyzer;

import com.jvminsights.model.GCEvent;
import com.jvminsights.model.JVMMetrics;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

/**
 * GarbageCollectionAnalyzer - Analyzes garbage collection behavior and detects performance issues.
 * 
 * This class is crucial for understanding application performance. It:
 * - Tracks all GC events and identifies patterns
 * - Detects memory leaks (memory not being freed)
 * - Identifies excessive GC activity (GC thrashing)
 * - Calculates GC overhead and efficiency
 * - Provides recommendations for JVM tuning
 * 
 * Memory Leak Detection:
 * A memory leak occurs when objects are no longer needed but cannot be garbage collected.
 * We detect this by looking for:
 * - Steadily increasing heap usage after GC
 * - Low GC efficiency (not much memory freed)
 * - Frequent Full GC with minimal memory recovery
 * 
 * GC Thrashing:
 * Occurs when the JVM spends too much time doing GC and not enough doing useful work.
 * Signs: GC overhead > 10%, very frequent collections, long pause times
 * 
 * @author JVM Insights Team
 * @version 1.0.0
 */
public class GarbageCollectionAnalyzer {
    
    private static final Logger logger = LogManager.getLogger(GarbageCollectionAnalyzer.class);
    
    // ========== CONFIGURATION CONSTANTS ==========
    
    // GC overhead threshold - if GC takes more than this % of time, it's problematic
    private static final double GC_OVERHEAD_THRESHOLD = 10.0; // 10%
    
    // Pause time thresholds
    private static final long WARNING_PAUSE_TIME = 1000;   // 1 second
    private static final long CRITICAL_PAUSE_TIME = 5000;  // 5 seconds
    
    // Memory leak detection - if heap stays above this % after GC, investigate
    private static final double MEMORY_LEAK_THRESHOLD = 85.0; // 85%
    
    // Number of consecutive high-memory GCs before declaring potential leak
    private static final int LEAK_DETECTION_SAMPLES = 5;
    
    // ========== DATA STORAGE ==========
    
    // Thread-safe list of all GC events (CopyOnWriteArrayList for concurrent access)
    private final List<GCEvent> gcEvents = new CopyOnWriteArrayList<>();
    
    // Track previous GC counts to detect new collections
    private final Map<String, Long> previousGcCounts = new HashMap<>();
    private final Map<String, Long> previousGcTimes = new HashMap<>();
    
    // Track heap usage after GC for leak detection
    private final List<Double> postGcHeapUsage = new ArrayList<>();
    
    // Reference to GC beans for collecting GC events
    private final List<GarbageCollectorMXBean> gcBeans;
    
    // Analysis start time
    private final LocalDateTime analysisStartTime;
    
    /**
     * Constructor - Initializes the GC analyzer.
     */
    public GarbageCollectionAnalyzer() {
        this.gcBeans = ManagementFactory.getGarbageCollectorMXBeans();
        this.analysisStartTime = LocalDateTime.now();
        
        // Initialize previous counts
        for (GarbageCollectorMXBean gcBean : gcBeans) {
            String name = gcBean.getName();
            previousGcCounts.put(name, gcBean.getCollectionCount());
            previousGcTimes.put(name, gcBean.getCollectionTime());
        }
        
        logger.info("GC Analyzer initialized - monitoring {} collectors", gcBeans.size());
    }
    
    /**
     * Analyze current GC state and detect new GC events.
     * Should be called periodically along with metrics collection.
     * 
     * @param currentMetrics Current JVM metrics snapshot
     */
    public void analyzeGarbageCollection(JVMMetrics currentMetrics) {
        try {
            // Check each garbage collector for new collections
            for (GarbageCollectorMXBean gcBean : gcBeans) {
                String collectorName = gcBean.getName();
                long currentCount = gcBean.getCollectionCount();
                long currentTime = gcBean.getCollectionTime();
                
                // Get previous values
                long previousCount = previousGcCounts.getOrDefault(collectorName, 0L);
                long previousTime = previousGcTimes.getOrDefault(collectorName, 0L);
                
                // Check if a new collection occurred
                if (currentCount > previousCount) {
                    // Calculate the pause time for this collection
                    // Note: This is an approximation - we get average time per collection
                    long timeDelta = currentTime - previousTime;
                    long countDelta = currentCount - previousCount;
                    long averagePauseTime = countDelta > 0 ? timeDelta / countDelta : timeDelta;
                    
                    // Determine GC type based on collector name
                    String gcType = determineGcType(collectorName);
                    
                    // Create GC event
                    GCEvent event = new GCEvent(
                        LocalDateTime.now(),
                        collectorName,
                        gcType,
                        averagePauseTime,
                        currentMetrics.getHeapUsed(), // Before (approximation)
                        currentMetrics.getHeapUsed(), // After (approximation)
                        currentCount
                    );
                    
                    gcEvents.add(event);
                    
                    // Log event if problematic
                    if (event.isProblematic()) {
                        logger.warn("Problematic GC event detected: {}", event);
                    }
                    
                    // Track heap usage for leak detection
                    postGcHeapUsage.add(currentMetrics.getHeapUsagePercent());
                    
                    // Keep only recent samples (last 100)
                    if (postGcHeapUsage.size() > 100) {
                        postGcHeapUsage.remove(0);
                    }
                }
                
                // Update previous values
                previousGcCounts.put(collectorName, currentCount);
                previousGcTimes.put(collectorName, currentTime);
            }
            
        } catch (Exception e) {
            logger.error("Error analyzing garbage collection", e);
        }
    }
    
    /**
     * Determine GC type from collector name.
     * Different JVMs use different naming conventions.
     * 
     * @param collectorName Name of the garbage collector
     * @return "Minor", "Major", or "Full"
     */
    private String determineGcType(String collectorName) {
        String lowerName = collectorName.toLowerCase();
        
        // Young generation collectors (Minor GC)
        if (lowerName.contains("young") || 
            lowerName.contains("scavenge") || 
            lowerName.contains("copy")) {
            return "Minor";
        }
        
        // Old generation collectors (Major/Full GC)
        if (lowerName.contains("old") || 
            lowerName.contains("marksweep") || 
            lowerName.contains("cms") ||
            lowerName.contains("g1") && lowerName.contains("mixed")) {
            return "Major";
        }
        
        // Full GC
        if (lowerName.contains("full")) {
            return "Full";
        }
        
        return "Unknown";
    }
    
    /**
     * Detect if there's a potential memory leak.
     * 
     * A memory leak is suspected when:
     * 1. Heap usage after GC remains consistently high (> 85%)
     * 2. This pattern continues for multiple consecutive GCs
     * 3. Memory usage is trending upward
     * 
     * @return true if memory leak is suspected
     */
    public boolean detectMemoryLeak() {
        // Need enough samples
        if (postGcHeapUsage.size() < LEAK_DETECTION_SAMPLES) {
            return false;
        }
        
        // Get recent samples
        List<Double> recentSamples = postGcHeapUsage.subList(
            Math.max(0, postGcHeapUsage.size() - LEAK_DETECTION_SAMPLES),
            postGcHeapUsage.size()
        );
        
        // Check if all recent samples are above threshold
        boolean allHighMemory = recentSamples.stream()
            .allMatch(usage -> usage > MEMORY_LEAK_THRESHOLD);
        
        // Check if memory is trending upward
        boolean trendingUp = false;
        if (recentSamples.size() >= 3) {
            double first = recentSamples.get(0);
            double last = recentSamples.get(recentSamples.size() - 1);
            trendingUp = last > first;
        }
        
        return allHighMemory && trendingUp;
    }
    
    /**
     * Detect if the application is experiencing GC thrashing.
     * 
     * GC thrashing occurs when too much time is spent in garbage collection,
     * leaving little time for actual application work.
     * 
     * @param totalRuntime Total runtime in milliseconds
     * @return true if GC overhead is excessive
     */
    public boolean detectGcThrashing(long totalRuntime) {
        double gcOverhead = calculateGcOverhead(totalRuntime);
        return gcOverhead > GC_OVERHEAD_THRESHOLD;
    }
    
    /**
     * Calculate GC overhead as percentage of total runtime.
     * 
     * @param totalRuntime Total runtime in milliseconds
     * @return Percentage of time spent in GC (0.0 to 100.0)
     */
    public double calculateGcOverhead(long totalRuntime) {
        if (totalRuntime == 0) return 0.0;
        
        long totalGcTime = gcBeans.stream()
            .mapToLong(GarbageCollectorMXBean::getCollectionTime)
            .sum();
        
        return (totalGcTime * 100.0) / totalRuntime;
    }
    
    /**
     * Get total number of GC events collected.
     */
    public int getTotalGcEvents() {
        return gcEvents.size();
    }
    
    /**
     * Get all GC events.
     */
    public List<GCEvent> getAllGcEvents() {
        return new ArrayList<>(gcEvents);
    }
    
    /**
     * Get only problematic GC events (high pause time or low efficiency).
     */
    public List<GCEvent> getProblematicEvents() {
        return gcEvents.stream()
            .filter(GCEvent::isProblematic)
            .collect(Collectors.toList());
    }
    
    /**
     * Calculate average GC pause time across all events.
     */
    public double getAverageGcPauseTime() {
        if (gcEvents.isEmpty()) return 0.0;
        
        return gcEvents.stream()
            .mapToLong(GCEvent::getPauseTime)
            .average()
            .orElse(0.0);
    }
    
    /**
     * Get maximum GC pause time observed.
     */
    public long getMaxGcPauseTime() {
        return gcEvents.stream()
            .mapToLong(GCEvent::getPauseTime)
            .max()
            .orElse(0L);
    }
    
    /**
     * Calculate GC frequency (collections per minute).
     */
    public double getGcFrequency() {
        if (gcEvents.isEmpty()) return 0.0;
        
        long runtimeMinutes = java.time.Duration.between(
            analysisStartTime, 
            LocalDateTime.now()
        ).toMinutes();
        
        if (runtimeMinutes == 0) runtimeMinutes = 1;
        
        return (double) gcEvents.size() / runtimeMinutes;
    }
    
    /**
     * Generate performance recommendations based on GC analysis.
     * 
     * @return List of recommendations for improving GC performance
     */
    public List<String> generateRecommendations() {
        List<String> recommendations = new ArrayList<>();
        
        // Check for memory leak
        if (detectMemoryLeak()) {
            recommendations.add("⚠️ CRITICAL: Potential memory leak detected! " +
                "Heap usage remains high after GC. Use heap dump analysis to identify leak source.");
        }
        
        // Check for GC thrashing
        long runtime = java.time.Duration.between(analysisStartTime, LocalDateTime.now()).toMillis();
        if (detectGcThrashing(runtime)) {
            recommendations.add("⚠️ WARNING: GC thrashing detected! " +
                String.format("%.1f%% of time spent in GC. Consider increasing heap size.", 
                    calculateGcOverhead(runtime)));
        }
        
        // Check for long pause times
        long maxPause = getMaxGcPauseTime();
        if (maxPause > CRITICAL_PAUSE_TIME) {
            recommendations.add(String.format(
                "⚠️ CRITICAL: Very long GC pause detected (%dms). " +
                "Consider using a low-latency GC like G1, ZGC, or Shenandoah.", 
                maxPause));
        } else if (maxPause > WARNING_PAUSE_TIME) {
            recommendations.add(String.format(
                "⚠️ WARNING: Long GC pause detected (%dms). Monitor for user impact.", 
                maxPause));
        }
        
        // Check GC frequency
        double frequency = getGcFrequency();
        if (frequency > 10) {
            recommendations.add(String.format(
                "ℹ️ INFO: High GC frequency (%.1f collections/minute). " +
                "Consider increasing young generation size.", 
                frequency));
        }
        
        // Check for problematic events
        int problematicCount = getProblematicEvents().size();
        if (problematicCount > gcEvents.size() * 0.2) { // More than 20% problematic
            recommendations.add(String.format(
                "⚠️ WARNING: %d out of %d GC events (%.1f%%) were problematic. " +
                "Review application memory usage patterns.", 
                problematicCount, gcEvents.size(), 
                (problematicCount * 100.0 / gcEvents.size())));
        }
        
        // If no issues found
        if (recommendations.isEmpty()) {
            recommendations.add("✅ GOOD: GC performance looks healthy! No issues detected.");
        }
        
        return recommendations;
    }
    
    /**
     * Generate a comprehensive GC analysis report.
     */
    public String generateAnalysisReport() {
        StringBuilder report = new StringBuilder();
        report.append("╔════════════════════════════════════════════════════════════════╗\n");
        report.append("║          GARBAGE COLLECTION ANALYSIS REPORT                   ║\n");
        report.append("╚════════════════════════════════════════════════════════════════╝\n\n");
        
        // Summary statistics
        report.append("📊 GC STATISTICS:\n");
        report.append(String.format("   Total GC Events: %d\n", getTotalGcEvents()));
        report.append(String.format("   Problematic Events: %d\n", getProblematicEvents().size()));
        report.append(String.format("   Average Pause Time: %.2f ms\n", getAverageGcPauseTime()));
        report.append(String.format("   Max Pause Time: %d ms\n", getMaxGcPauseTime()));
        report.append(String.format("   GC Frequency: %.2f collections/minute\n", getGcFrequency()));
        
        long runtime = java.time.Duration.between(analysisStartTime, LocalDateTime.now()).toMillis();
        report.append(String.format("   GC Overhead: %.2f%%\n\n", calculateGcOverhead(runtime)));
        
        // Recommendations
        report.append("💡 RECOMMENDATIONS:\n");
        for (String recommendation : generateRecommendations()) {
            report.append("   " + recommendation + "\n");
        }
        
        return report.toString();
    }
    
    /**
     * Clear all collected GC events (useful for starting fresh analysis).
     */
    public void reset() {
        gcEvents.clear();
        postGcHeapUsage.clear();
        logger.info("GC Analyzer reset - cleared all collected data");
    }
}
