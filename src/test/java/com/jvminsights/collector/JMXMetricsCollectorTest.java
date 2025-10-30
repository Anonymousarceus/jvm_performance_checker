package com.jvminsights.collector;

import com.jvminsights.model.JVMMetrics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for JMXMetricsCollector.
 * 
 * These tests verify that the metrics collector:
 * - Successfully initializes with JMX beans
 * - Collects valid metrics data
 * - Handles errors gracefully
 * - Returns consistent data types
 * 
 * @author JVM Insights Team
 * @version 1.0.0
 */
public class JMXMetricsCollectorTest {
    
    private JMXMetricsCollector collector;
    
    /**
     * Set up test fixture - runs before each test method.
     */
    @BeforeEach
    public void setUp() {
        collector = new JMXMetricsCollector();
    }
    
    /**
     * Test that collector can be instantiated successfully.
     */
    @Test
    public void testCollectorInstantiation() {
        assertNotNull(collector, "Collector should be instantiated");
    }
    
    /**
     * Test that metrics collection returns valid data.
     */
    @Test
    public void testCollectMetrics() {
        JVMMetrics metrics = collector.collectMetrics();
        
        assertNotNull(metrics, "Metrics should not be null");
        assertNotNull(metrics.getTimestamp(), "Timestamp should not be null");
        
        // Heap metrics should be non-negative
        assertTrue(metrics.getHeapUsed() >= 0, "Heap used should be non-negative");
        assertTrue(metrics.getHeapMax() > 0, "Heap max should be positive");
        assertTrue(metrics.getHeapCommitted() >= 0, "Heap committed should be non-negative");
        
        // Thread count should be positive (at least one thread running)
        assertTrue(metrics.getThreadCount() > 0, "Thread count should be positive");
        
        // GC count should be non-negative
        assertTrue(metrics.getGcCount() >= 0, "GC count should be non-negative");
    }
    
    /**
     * Test that heap usage percentage is calculated correctly.
     */
    @Test
    public void testHeapUsagePercentage() {
        JVMMetrics metrics = collector.collectMetrics();
        double heapUsagePercent = metrics.getHeapUsagePercent();
        
        assertTrue(heapUsagePercent >= 0, "Heap usage % should be non-negative");
        assertTrue(heapUsagePercent <= 100, "Heap usage % should not exceed 100");
    }
    
    /**
     * Test that GC names can be retrieved.
     */
    @Test
    public void testGetGarbageCollectorNames() {
        String[] gcNames = collector.getGarbageCollectorNames();
        
        assertNotNull(gcNames, "GC names should not be null");
        assertTrue(gcNames.length > 0, "Should have at least one GC");
    }
    
    /**
     * Test that JVM info can be retrieved.
     */
    @Test
    public void testGetJvmInfo() {
        String jvmInfo = collector.getJvmInfo();
        
        assertNotNull(jvmInfo, "JVM info should not be null");
        assertFalse(jvmInfo.isEmpty(), "JVM info should not be empty");
        assertTrue(jvmInfo.contains("version"), "JVM info should contain version");
    }
    
    /**
     * Test multiple consecutive metric collections.
     */
    @Test
    public void testMultipleCollections() {
        JVMMetrics metrics1 = collector.collectMetrics();
        
        // Wait a bit
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            fail("Thread sleep interrupted");
        }
        
        JVMMetrics metrics2 = collector.collectMetrics();
        
        assertNotNull(metrics1, "First metrics should not be null");
        assertNotNull(metrics2, "Second metrics should not be null");
        
        // Timestamps should be different
        assertTrue(metrics2.getTimestamp().isAfter(metrics1.getTimestamp()),
            "Second metrics timestamp should be after first");
    }
    
    /**
     * Test that metrics remain consistent across collections.
     */
    @Test
    public void testMetricsConsistency() {
        JVMMetrics metrics = collector.collectMetrics();
        
        // Heap used should not exceed heap committed
        assertTrue(metrics.getHeapUsed() <= metrics.getHeapCommitted(),
            "Heap used should not exceed committed");
        
        // Heap committed should not exceed heap max
        assertTrue(metrics.getHeapCommitted() <= metrics.getHeapMax(),
            "Heap committed should not exceed max");
        
        // Daemon threads should not exceed total threads
        assertTrue(metrics.getDaemonThreadCount() <= metrics.getThreadCount(),
            "Daemon threads should not exceed total threads");
    }
}
