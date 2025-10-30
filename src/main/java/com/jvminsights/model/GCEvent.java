package com.jvminsights.model;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * GCEvent - Represents a single garbage collection event.
 * 
 * Each time the JVM performs garbage collection (GC), this class captures
 * important details about that event. This data is crucial for:
 * - Identifying performance bottlenecks (long pause times)
 * - Detecting memory leaks (increasing memory after GC)
 * - Understanding GC patterns and frequency
 * 
 * GC Types:
 * - Young/Minor GC: Collects from young generation (fast, frequent)
 * - Old/Major GC: Collects from old generation (slower, less frequent)
 * - Full GC: Collects entire heap (slowest, should be rare)
 * 
 * @author JVM Insights Team
 * @version 1.0.0
 */
public class GCEvent {
    
    // When this GC event started
    private final LocalDateTime timestamp;
    
    // Name of the garbage collector (e.g., "G1 Young Generation", "PS MarkSweep")
    private final String collectorName;
    
    // Type of collection: "Minor", "Major", or "Full"
    private final String gcType;
    
    // How long the GC paused the application (milliseconds)
    // Lower is better - long pauses affect application responsiveness
    private final long pauseTime;
    
    // Memory state before garbage collection
    private final long memoryBefore;
    
    // Memory state after garbage collection
    private final long memoryAfter;
    
    // Total collection count at the time of this event
    private final long collectionCount;
    
    /**
     * Constructor - Creates a new GC event record.
     * 
     * @param timestamp When the GC occurred
     * @param collectorName Name of the GC algorithm used
     * @param gcType Type of GC (Minor/Major/Full)
     * @param pauseTime Duration of GC pause in milliseconds
     * @param memoryBefore Heap memory used before GC (bytes)
     * @param memoryAfter Heap memory used after GC (bytes)
     * @param collectionCount Total number of collections by this collector
     */
    public GCEvent(LocalDateTime timestamp, String collectorName, String gcType,
                   long pauseTime, long memoryBefore, long memoryAfter, 
                   long collectionCount) {
        this.timestamp = timestamp;
        this.collectorName = collectorName;
        this.gcType = gcType;
        this.pauseTime = pauseTime;
        this.memoryBefore = memoryBefore;
        this.memoryAfter = memoryAfter;
        this.collectionCount = collectionCount;
    }
    
    // ========== GETTER METHODS ==========
    
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getCollectorName() { return collectorName; }
    public String getGcType() { return gcType; }
    public long getPauseTime() { return pauseTime; }
    public long getMemoryBefore() { return memoryBefore; }
    public long getMemoryAfter() { return memoryAfter; }
    public long getCollectionCount() { return collectionCount; }
    
    /**
     * Calculate how much memory was freed by this GC event.
     * Positive value = memory was successfully reclaimed
     * Zero or negative = potential memory leak (no memory freed)
     * 
     * @return Bytes of memory reclaimed
     */
    public long getMemoryReclaimed() {
        return memoryBefore - memoryAfter;
    }
    
    /**
     * Calculate the efficiency of this GC event.
     * This tells us what percentage of memory was freed.
     * 
     * Example: If heap was 100MB before and 30MB after, efficiency = 70%
     * 
     * @return Percentage of memory reclaimed (0.0 to 100.0)
     */
    public double getGcEfficiency() {
        if (memoryBefore == 0) return 0.0;
        return (getMemoryReclaimed() * 100.0) / memoryBefore;
    }
    
    /**
     * Determine if this GC event indicates a potential problem.
     * Warning signs:
     * - Pause time > 1000ms (1 second) - affects user experience
     * - GC efficiency < 10% - not freeing much memory (possible leak)
     * 
     * @return true if this GC event shows warning signs
     */
    public boolean isProblematic() {
        return pauseTime > 1000 || getGcEfficiency() < 10.0;
    }
    
    /**
     * Get a severity level for this GC event.
     * Used for alerting and visualization.
     * 
     * @return "CRITICAL", "WARNING", or "NORMAL"
     */
    public String getSeverity() {
        if (pauseTime > 5000 || getGcEfficiency() < 5.0) {
            return "CRITICAL";
        } else if (pauseTime > 1000 || getGcEfficiency() < 10.0) {
            return "WARNING";
        } else {
            return "NORMAL";
        }
    }
    
    /**
     * Format memory values for display.
     * 
     * @param bytes Memory in bytes
     * @return Formatted string with appropriate unit (KB, MB, GB)
     */
    private String formatMemory(long bytes) {
        if (bytes >= 1024 * 1024 * 1024) {
            return String.format("%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0));
        } else if (bytes >= 1024 * 1024) {
            return String.format("%.2f MB", bytes / (1024.0 * 1024.0));
        } else {
            return String.format("%.2f KB", bytes / 1024.0);
        }
    }
    
    /**
     * Generate a human-readable string representation of this GC event.
     */
    @Override
    public String toString() {
        return String.format(
            "GCEvent[%s | %s | %s | Pause: %dms | Memory: %s -> %s (%.1f%% freed) | %s]",
            timestamp,
            collectorName,
            gcType,
            pauseTime,
            formatMemory(memoryBefore),
            formatMemory(memoryAfter),
            getGcEfficiency(),
            getSeverity()
        );
    }
}
