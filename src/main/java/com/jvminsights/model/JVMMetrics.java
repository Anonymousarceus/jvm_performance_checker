package com.jvminsights.model;

import java.time.LocalDateTime;

/**
 * JVMMetrics - Data model representing a snapshot of JVM performance metrics at a specific point in time.
 * 
 * This class stores all essential JVM metrics including memory usage, thread information,
 * garbage collection statistics, and CPU utilization. Each instance represents one 
 * monitoring sample that can be collected, analyzed, and displayed.
 * 
 * Key Metrics Tracked:
 * - Heap Memory: Used, committed, and maximum heap sizes
 * - Non-Heap Memory: Used for JVM internals (classes, methods, etc.)
 * - Threads: Total thread count and their states
 * - Garbage Collection: Number of collections and total time spent in GC
 * - CPU: Process CPU usage percentage
 * 
 * @author JVM Insights Team
 * @version 1.0.0
 */
public class JVMMetrics {
    
    // Timestamp when these metrics were collected
    private final LocalDateTime timestamp;
    
    // ========== HEAP MEMORY METRICS ==========
    // Heap is where Java objects are stored during runtime
    private final long heapUsed;        // Current heap memory being used (bytes)
    private final long heapCommitted;   // Memory guaranteed to be available to JVM (bytes)
    private final long heapMax;         // Maximum heap size that can grow to (bytes)
    
    // ========== NON-HEAP MEMORY METRICS ==========
    // Non-heap includes metaspace, code cache, compressed class space
    private final long nonHeapUsed;     // Current non-heap memory used (bytes)
    private final long nonHeapCommitted; // Non-heap memory committed (bytes)
    
    // ========== THREAD METRICS ==========
    private final int threadCount;      // Total number of live threads
    private final int daemonThreadCount; // Number of daemon threads
    private final int peakThreadCount;  // Highest thread count since JVM started
    
    // ========== GARBAGE COLLECTION METRICS ==========
    private final long gcCount;         // Total number of GC collections
    private final long gcTime;          // Total time spent in GC (milliseconds)
    
    // ========== CPU METRICS ==========
    private final double cpuUsage;      // CPU usage by this JVM process (0.0 to 100.0)
    
    // ========== CLASS LOADING METRICS ==========
    private final int loadedClassCount; // Number of currently loaded classes
    private final long totalLoadedClassCount; // Total classes loaded since JVM started
    private final long unloadedClassCount;    // Total classes unloaded
    
    /**
     * Constructor - Creates a new JVMMetrics snapshot with all performance data.
     * 
     * This constructor is typically called by the MetricsCollector after gathering
     * all current JVM statistics through JMX (Java Management Extensions).
     * 
     * @param timestamp When these metrics were collected
     * @param heapUsed Current heap memory usage in bytes
     * @param heapCommitted Committed heap memory in bytes
     * @param heapMax Maximum heap memory in bytes
     * @param nonHeapUsed Current non-heap memory usage in bytes
     * @param nonHeapCommitted Committed non-heap memory in bytes
     * @param threadCount Total number of live threads
     * @param daemonThreadCount Number of daemon threads
     * @param peakThreadCount Peak thread count
     * @param gcCount Total garbage collections performed
     * @param gcTime Total time spent in garbage collection (ms)
     * @param cpuUsage CPU usage percentage (0-100)
     * @param loadedClassCount Currently loaded classes
     * @param totalLoadedClassCount Total classes ever loaded
     * @param unloadedClassCount Total classes unloaded
     */
    public JVMMetrics(LocalDateTime timestamp, long heapUsed, long heapCommitted, 
                      long heapMax, long nonHeapUsed, long nonHeapCommitted,
                      int threadCount, int daemonThreadCount, int peakThreadCount,
                      long gcCount, long gcTime, double cpuUsage,
                      int loadedClassCount, long totalLoadedClassCount, 
                      long unloadedClassCount) {
        this.timestamp = timestamp;
        this.heapUsed = heapUsed;
        this.heapCommitted = heapCommitted;
        this.heapMax = heapMax;
        this.nonHeapUsed = nonHeapUsed;
        this.nonHeapCommitted = nonHeapCommitted;
        this.threadCount = threadCount;
        this.daemonThreadCount = daemonThreadCount;
        this.peakThreadCount = peakThreadCount;
        this.gcCount = gcCount;
        this.gcTime = gcTime;
        this.cpuUsage = cpuUsage;
        this.loadedClassCount = loadedClassCount;
        this.totalLoadedClassCount = totalLoadedClassCount;
        this.unloadedClassCount = unloadedClassCount;
    }
    
    // ========== GETTER METHODS ==========
    // These provide read-only access to the metrics data
    
    public LocalDateTime getTimestamp() { return timestamp; }
    
    public long getHeapUsed() { return heapUsed; }
    public long getHeapCommitted() { return heapCommitted; }
    public long getHeapMax() { return heapMax; }
    
    public long getNonHeapUsed() { return nonHeapUsed; }
    public long getNonHeapCommitted() { return nonHeapCommitted; }
    
    public int getThreadCount() { return threadCount; }
    public int getDaemonThreadCount() { return daemonThreadCount; }
    public int getPeakThreadCount() { return peakThreadCount; }
    
    public long getGcCount() { return gcCount; }
    public long getGcTime() { return gcTime; }
    
    public double getCpuUsage() { return cpuUsage; }
    
    public int getLoadedClassCount() { return loadedClassCount; }
    public long getTotalLoadedClassCount() { return totalLoadedClassCount; }
    public long getUnloadedClassCount() { return unloadedClassCount; }
    
    /**
     * Calculate heap usage percentage.
     * This helps identify if the application is approaching memory limits.
     * 
     * @return Percentage of heap used (0.0 to 100.0)
     */
    public double getHeapUsagePercent() {
        if (heapMax == 0) return 0.0;
        return (heapUsed * 100.0) / heapMax;
    }
    
    /**
     * Calculate average GC pause time per collection.
     * Higher values indicate longer GC pauses which can affect application performance.
     * 
     * @return Average GC time in milliseconds per collection
     */
    public double getAverageGcTime() {
        if (gcCount == 0) return 0.0;
        return (double) gcTime / gcCount;
    }
    
    /**
     * Convert bytes to megabytes for easier readability.
     * 
     * @param bytes Size in bytes
     * @return Size in megabytes (MB)
     */
    public static double bytesToMB(long bytes) {
        return bytes / (1024.0 * 1024.0);
    }
    
    /**
     * Convert bytes to gigabytes for very large values.
     * 
     * @param bytes Size in bytes
     * @return Size in gigabytes (GB)
     */
    public static double bytesToGB(long bytes) {
        return bytes / (1024.0 * 1024.0 * 1024.0);
    }
    
    /**
     * Generate a human-readable string representation of these metrics.
     * Useful for logging and debugging.
     */
    @Override
    public String toString() {
        return String.format(
            "JVMMetrics[timestamp=%s, heap=%.2fMB/%.2fMB (%.1f%%), threads=%d, gc=%d collections (%.2fms avg), cpu=%.1f%%]",
            timestamp,
            bytesToMB(heapUsed),
            bytesToMB(heapMax),
            getHeapUsagePercent(),
            threadCount,
            gcCount,
            getAverageGcTime(),
            cpuUsage
        );
    }
}
