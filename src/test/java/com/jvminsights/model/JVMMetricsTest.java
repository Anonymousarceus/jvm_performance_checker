package com.jvminsights.model;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for JVMMetrics model class.
 * 
 * @author JVM Insights Team
 * @version 1.0.0
 */
public class JVMMetricsTest {
    
    /**
     * Test creating a JVMMetrics instance with valid data.
     */
    @Test
    public void testCreateMetrics() {
        LocalDateTime timestamp = LocalDateTime.now();
        
        JVMMetrics metrics = new JVMMetrics(
            timestamp,
            100 * 1024 * 1024, // 100 MB heap used
            200 * 1024 * 1024, // 200 MB heap committed
            512 * 1024 * 1024, // 512 MB heap max
            50 * 1024 * 1024,  // 50 MB non-heap used
            100 * 1024 * 1024, // 100 MB non-heap committed
            25,  // 25 threads
            5,   // 5 daemon threads
            30,  // 30 peak threads
            10,  // 10 GC collections
            500, // 500ms total GC time
            12.5, // 12.5% CPU
            1000, // 1000 loaded classes
            1500, // 1500 total loaded
            500   // 500 unloaded
        );
        
        assertNotNull(metrics);
        assertEquals(timestamp, metrics.getTimestamp());
        assertEquals(25, metrics.getThreadCount());
        assertEquals(10, metrics.getGcCount());
    }
    
    /**
     * Test heap usage percentage calculation.
     */
    @Test
    public void testHeapUsagePercent() {
        JVMMetrics metrics = new JVMMetrics(
            LocalDateTime.now(),
            256 * 1024 * 1024, // 256 MB used
            400 * 1024 * 1024, // 400 MB committed
            512 * 1024 * 1024, // 512 MB max
            0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0
        );
        
        double expectedPercent = (256.0 / 512.0) * 100.0; // 50%
        assertEquals(expectedPercent, metrics.getHeapUsagePercent(), 0.01);
    }
    
    /**
     * Test average GC time calculation.
     */
    @Test
    public void testAverageGcTime() {
        JVMMetrics metrics = new JVMMetrics(
            LocalDateTime.now(),
            0, 0, 0, 0, 0, 0, 0, 0,
            10,   // 10 GC collections
            1000, // 1000ms total time
            0, 0, 0, 0
        );
        
        assertEquals(100.0, metrics.getAverageGcTime(), 0.01); // 1000ms / 10 = 100ms avg
    }
    
    /**
     * Test bytes to MB conversion.
     */
    @Test
    public void testBytesToMB() {
        long bytes = 1024 * 1024 * 100; // 100 MB in bytes
        double mb = JVMMetrics.bytesToMB(bytes);
        
        assertEquals(100.0, mb, 0.01);
    }
    
    /**
     * Test bytes to GB conversion.
     */
    @Test
    public void testBytesToGB() {
        long bytes = 1024L * 1024L * 1024L * 2; // 2 GB in bytes
        double gb = JVMMetrics.bytesToGB(bytes);
        
        assertEquals(2.0, gb, 0.01);
    }
    
    /**
     * Test toString method generates valid output.
     */
    @Test
    public void testToString() {
        JVMMetrics metrics = new JVMMetrics(
            LocalDateTime.now(),
            100 * 1024 * 1024, 200 * 1024 * 1024, 512 * 1024 * 1024,
            50 * 1024 * 1024, 100 * 1024 * 1024,
            25, 5, 30, 10, 500, 12.5, 1000, 1500, 500
        );
        
        String str = metrics.toString();
        assertNotNull(str);
        assertTrue(str.contains("JVMMetrics"));
        assertTrue(str.contains("heap"));
        assertTrue(str.contains("threads"));
    }
}
