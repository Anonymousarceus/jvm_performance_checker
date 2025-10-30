package com.jvminsights.collector;

import com.jvminsights.model.JVMMetrics;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.management.*;
import java.lang.management.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * JMXMetricsCollector - Collects real-time JVM performance metrics using JMX (Java Management Extensions).
 * 
 * This is the heart of our monitoring system. It connects to the JVM's internal management
 * beans (MBeans) to extract performance data. Think of MBeans as sensors inside the JVM
 * that expose runtime information.
 * 
 * Key Components:
 * - MemoryMXBean: Provides heap and non-heap memory information
 * - ThreadMXBean: Provides thread statistics
 * - GarbageCollectorMXBean: Provides GC statistics
 * - OperatingSystemMXBean: Provides CPU and system information
 * - ClassLoadingMXBean: Provides class loading statistics
 * 
 * Why JMX?
 * - Low overhead (minimal performance impact)
 * - Built into the JVM (no external dependencies)
 * - Provides comprehensive metrics
 * - Industry standard for Java monitoring
 * 
 * @author JVM Insights Team
 * @version 1.0.0
 */
public class JMXMetricsCollector {
    
    // Logger for tracking collector activity and debugging
    private static final Logger logger = LogManager.getLogger(JMXMetricsCollector.class);
    
    // ========== JMX MANAGEMENT BEANS ==========
    // These are our "sensors" into the JVM
    
    private final MemoryMXBean memoryBean;              // Memory information
    private final ThreadMXBean threadBean;               // Thread information
    private final List<GarbageCollectorMXBean> gcBeans; // GC information
    private final ClassLoadingMXBean classLoadingBean;   // Class loading info
    private final OperatingSystemMXBean osBean;          // OS and CPU info
    
    // Track previous GC counts to detect new collections
    private long previousGcCount = 0;
    private long previousGcTime = 0;
    
    /**
     * Constructor - Initializes the metrics collector by obtaining references
     * to all the JMX management beans we need.
     * 
     * ManagementFactory is the gateway to JVM monitoring - it provides access
     * to all the management beans exposed by the platform.
     */
    public JMXMetricsCollector() {
        logger.info("Initializing JMX Metrics Collector...");
        
        // Get memory management bean
        // This provides heap and non-heap memory usage information
        this.memoryBean = ManagementFactory.getMemoryMXBean();
        
        // Get thread management bean
        // This provides thread count, daemon threads, and peak threads
        this.threadBean = ManagementFactory.getThreadMXBean();
        
        // Get all garbage collector beans
        // Different JVMs may have different GC algorithms, so we get all of them
        // Examples: G1 Young Generation, G1 Old Generation, Parallel Scavenge, etc.
        this.gcBeans = ManagementFactory.getGarbageCollectorMXBeans();
        
        // Get class loading management bean
        // Tracks loaded, unloaded, and total classes
        this.classLoadingBean = ManagementFactory.getClassLoadingMXBean();
        
        // Get operating system management bean
        // Provides CPU usage and system information
        this.osBean = ManagementFactory.getOperatingSystemMXBean();
        
        logger.info("JMX Metrics Collector initialized successfully");
        logger.info("Detected {} garbage collectors: {}", 
            gcBeans.size(), 
            gcBeans.stream().map(MemoryManagerMXBean::getName).toArray());
    }
    
    /**
     * Collect current JVM metrics snapshot.
     * 
     * This is the main method that gathers all performance data from the JVM.
     * It should be called periodically (e.g., every 5 seconds) to track metrics over time.
     * 
     * Process:
     * 1. Get current timestamp
     * 2. Collect heap memory usage
     * 3. Collect non-heap memory usage
     * 4. Collect thread statistics
     * 5. Aggregate garbage collection statistics
     * 6. Collect CPU usage
     * 7. Collect class loading statistics
     * 8. Create and return JVMMetrics object
     * 
     * @return JVMMetrics object containing current snapshot of all metrics
     */
    public JVMMetrics collectMetrics() {
        try {
            // Record the exact time these metrics were collected
            LocalDateTime timestamp = LocalDateTime.now();
            
            // ========== COLLECT HEAP MEMORY METRICS ==========
            // Heap memory is where Java objects live
            MemoryUsage heapMemory = memoryBean.getHeapMemoryUsage();
            long heapUsed = heapMemory.getUsed();           // Currently used
            long heapCommitted = heapMemory.getCommitted(); // Guaranteed available
            long heapMax = heapMemory.getMax();             // Maximum possible
            
            // ========== COLLECT NON-HEAP MEMORY METRICS ==========
            // Non-heap includes: Metaspace (class metadata), Code Cache (compiled code),
            // Compressed Class Space, etc.
            MemoryUsage nonHeapMemory = memoryBean.getNonHeapMemoryUsage();
            long nonHeapUsed = nonHeapMemory.getUsed();
            long nonHeapCommitted = nonHeapMemory.getCommitted();
            
            // ========== COLLECT THREAD METRICS ==========
            int threadCount = threadBean.getThreadCount();              // Total live threads
            int daemonThreadCount = threadBean.getDaemonThreadCount(); // Daemon threads
            int peakThreadCount = threadBean.getPeakThreadCount();     // Highest ever
            
            // ========== COLLECT GARBAGE COLLECTION METRICS ==========
            // Sum up statistics from all garbage collectors
            long totalGcCount = 0;  // Total number of collections
            long totalGcTime = 0;   // Total time spent in GC (milliseconds)
            
            for (GarbageCollectorMXBean gcBean : gcBeans) {
                long count = gcBean.getCollectionCount();
                long time = gcBean.getCollectionTime();
                
                // Some GC implementations may return -1 if metric not supported
                if (count > 0) {
                    totalGcCount += count;
                }
                if (time > 0) {
                    totalGcTime += time;
                }
            }
            
            // ========== COLLECT CPU METRICS ==========
            // Get CPU usage for this process
            // Note: getSystemLoadAverage() returns system-wide load, not process-specific
            double cpuUsage = getCpuUsage();
            
            // ========== COLLECT CLASS LOADING METRICS ==========
            int loadedClassCount = classLoadingBean.getLoadedClassCount();
            long totalLoadedClassCount = classLoadingBean.getTotalLoadedClassCount();
            long unloadedClassCount = classLoadingBean.getUnloadedClassCount();
            
            // Create and return the metrics snapshot
            JVMMetrics metrics = new JVMMetrics(
                timestamp,
                heapUsed, heapCommitted, heapMax,
                nonHeapUsed, nonHeapCommitted,
                threadCount, daemonThreadCount, peakThreadCount,
                totalGcCount, totalGcTime, cpuUsage,
                loadedClassCount, totalLoadedClassCount, unloadedClassCount
            );
            
            // Update previous GC counts for delta calculation next time
            previousGcCount = totalGcCount;
            previousGcTime = totalGcTime;
            
            logger.debug("Collected metrics: {}", metrics);
            
            return metrics;
            
        } catch (Exception e) {
            logger.error("Error collecting JVM metrics", e);
            // Return a metrics object with zero values rather than crashing
            return createEmptyMetrics();
        }
    }
    
    /**
     * Calculate CPU usage percentage for this JVM process.
     * 
     * This uses the OperatingSystemMXBean to get process CPU time.
     * The calculation involves comparing CPU time between samples.
     * 
     * @return CPU usage as percentage (0.0 to 100.0)
     */
    private double getCpuUsage() {
        try {
            // Try to get process CPU load (Java 7+)
            // This requires casting to com.sun.management.OperatingSystemMXBean
            if (osBean instanceof com.sun.management.OperatingSystemMXBean) {
                com.sun.management.OperatingSystemMXBean sunOsBean = 
                    (com.sun.management.OperatingSystemMXBean) osBean;
                
                // getProcessCpuLoad() returns value between 0.0 and 1.0
                // We multiply by 100 to get percentage
                double cpuLoad = sunOsBean.getProcessCpuLoad();
                
                // -1 means metric not available
                if (cpuLoad >= 0) {
                    return cpuLoad * 100.0;
                }
            }
        } catch (Exception e) {
            logger.warn("Unable to get CPU usage: {}", e.getMessage());
        }
        
        // Fallback: return system load average
        double systemLoad = osBean.getSystemLoadAverage();
        return systemLoad >= 0 ? systemLoad * 10 : 0.0; // Rough approximation
    }
    
    /**
     * Create an empty metrics object with zero values.
     * Used as a fallback when metrics collection fails.
     */
    private JVMMetrics createEmptyMetrics() {
        return new JVMMetrics(
            LocalDateTime.now(),
            0, 0, 0,  // heap
            0, 0,      // non-heap
            0, 0, 0,   // threads
            0, 0,      // gc
            0.0,       // cpu
            0, 0, 0    // classes
        );
    }
    
    /**
     * Get detailed information about all garbage collectors.
     * Useful for understanding which GC algorithm is being used.
     * 
     * @return Array of GC names (e.g., ["G1 Young Generation", "G1 Old Generation"])
     */
    public String[] getGarbageCollectorNames() {
        return gcBeans.stream()
            .map(MemoryManagerMXBean::getName)
            .toArray(String[]::new);
    }
    
    /**
     * Get JVM runtime information.
     * 
     * @return String with JVM name, version, and vendor
     */
    public String getJvmInfo() {
        RuntimeMXBean runtimeBean = ManagementFactory.getRuntimeMXBean();
        return String.format("%s (version %s, %s)",
            runtimeBean.getVmName(),
            runtimeBean.getVmVersion(),
            runtimeBean.getVmVendor()
        );
    }
    
    /**
     * Check if the JVM is running with optimal settings.
     * This can provide recommendations for JVM tuning.
     * 
     * @return true if JVM settings appear optimal
     */
    public boolean isJvmOptimallyConfigured() {
        // Check if heap size is explicitly set (not using defaults)
        MemoryUsage heapMemory = memoryBean.getHeapMemoryUsage();
        long heapMax = heapMemory.getMax();
        
        // Check if max heap is reasonable (at least 512MB)
        boolean reasonableHeapSize = heapMax >= 512 * 1024 * 1024;
        
        // Check if a modern GC is being used (G1, ZGC, Shenandoah)
        boolean modernGc = gcBeans.stream()
            .anyMatch(gc -> gc.getName().contains("G1") || 
                          gc.getName().contains("ZGC") || 
                          gc.getName().contains("Shenandoah"));
        
        return reasonableHeapSize && modernGc;
    }
}
