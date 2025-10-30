package com.jvminsights.demo;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * DemoApplication - Sample application that generates load for profiling.
 * 
 * This demo application is designed to showcase the profiler's capabilities by:
 * - Creating memory pressure (allocating and releasing objects)
 * - Triggering garbage collection events
 * - Consuming CPU cycles
 * - Creating threads
 * - Simulating real-world application behavior
 * 
 * Use Cases:
 * 1. Testing the profiler with various workloads
 * 2. Demonstrating GC analysis features
 * 3. Showing memory leak detection
 * 4. Creating realistic performance scenarios
 * 
 * Usage:
 * Run this application in one terminal, then run the profiler in another
 * to monitor this application's performance.
 * 
 * @author JVM Insights Team
 * @version 1.0.0
 */
public class DemoApplication {
    
    // Control flags
    private static volatile boolean running = true;
    private static final Random random = new Random();
    
    // Configuration
    private static final int NUM_THREADS = 5;
    private static final int RUNTIME_SECONDS = 300; // 5 minutes
    
    /**
     * Main method - Runs the demo application.
     */
    public static void main(String[] args) {
        System.out.println("╔═══════════════════════════════════════════════════════════╗");
        System.out.println("║          JVM Performance Profiler - Demo App             ║");
        System.out.println("╚═══════════════════════════════════════════════════════════╝");
        System.out.println();
        System.out.println("This demo application generates various workloads to");
        System.out.println("demonstrate the profiler's monitoring capabilities.");
        System.out.println();
        System.out.println("🚀 Starting demo application...");
        System.out.println("   Threads: " + NUM_THREADS);
        System.out.println("   Runtime: " + RUNTIME_SECONDS + " seconds");
        System.out.println();
        System.out.println("👉 Start the JVM Profiler to monitor this application!");
        System.out.println("   java -jar jvm-profiler.jar");
        System.out.println();
        
        // Setup shutdown hook
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\n\n🛑 Shutting down demo application...");
            running = false;
        }));
        
        // Create thread pool
        ExecutorService executor = Executors.newFixedThreadPool(NUM_THREADS);
        
        // Start different workloads
        executor.submit(new MemoryWorkload());
        executor.submit(new CPUWorkload());
        executor.submit(new DataProcessingWorkload());
        executor.submit(new CollectionWorkload());
        executor.submit(new StringWorkload());
        
        // Main thread monitors and reports status
        long startTime = System.currentTimeMillis();
        long endTime = startTime + (RUNTIME_SECONDS * 1000L);
        
        while (running && System.currentTimeMillis() < endTime) {
            try {
                Thread.sleep(10000); // Report every 10 seconds
                
                long elapsed = (System.currentTimeMillis() - startTime) / 1000;
                long remaining = (endTime - System.currentTimeMillis()) / 1000;
                
                // Get memory info
                Runtime runtime = Runtime.getRuntime();
                long usedMemory = (runtime.totalMemory() - runtime.freeMemory()) / 1024 / 1024;
                long totalMemory = runtime.totalMemory() / 1024 / 1024;
                
                System.out.println(String.format(
                    "⏱️  Runtime: %ds | Memory: %dMB/%dMB | Remaining: %ds",
                    elapsed, usedMemory, totalMemory, remaining
                ));
                
            } catch (InterruptedException e) {
                break;
            }
        }
        
        // Cleanup
        System.out.println("\n✅ Demo completed. Shutting down...");
        running = false;
        executor.shutdown();
        
        try {
            executor.awaitTermination(10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            executor.shutdownNow();
        }
        
        System.out.println("👋 Demo application terminated.");
    }
    
    /**
     * MemoryWorkload - Simulates memory allocation and deallocation.
     * This creates garbage that needs to be collected, triggering GC events.
     */
    static class MemoryWorkload implements Runnable {
        @Override
        public void run() {
            System.out.println("💾 Memory workload started");
            
            while (running) {
                try {
                    // Allocate large list of objects
                    List<byte[]> memory = new ArrayList<>();
                    
                    for (int i = 0; i < 100 && running; i++) {
                        // Allocate 1MB chunks
                        memory.add(new byte[1024 * 1024]);
                        Thread.sleep(50);
                    }
                    
                    // Clear some memory
                    memory.clear();
                    
                    // Small pause before next iteration
                    Thread.sleep(1000);
                    
                } catch (InterruptedException e) {
                    break;
                } catch (OutOfMemoryError e) {
                    System.out.println("⚠️  Out of memory in MemoryWorkload - recovering...");
                    System.gc(); // Request garbage collection
                    try {
                        Thread.sleep(2000);
                    } catch (InterruptedException ie) {
                        break;
                    }
                }
            }
            
            System.out.println("💾 Memory workload stopped");
        }
    }
    
    /**
     * CPUWorkload - Simulates CPU-intensive operations.
     */
    static class CPUWorkload implements Runnable {
        @Override
        public void run() {
            System.out.println("🖥️  CPU workload started");
            
            while (running) {
                try {
                    // Perform CPU-intensive calculation
                    double result = 0;
                    for (int i = 0; i < 1000000 && running; i++) {
                        result += Math.sqrt(i) * Math.sin(i);
                    }
                    
                    // Small pause
                    Thread.sleep(100);
                    
                } catch (InterruptedException e) {
                    break;
                }
            }
            
            System.out.println("🖥️  CPU workload stopped");
        }
    }
    
    /**
     * DataProcessingWorkload - Simulates data processing operations.
     */
    static class DataProcessingWorkload implements Runnable {
        @Override
        public void run() {
            System.out.println("📊 Data processing workload started");
            
            while (running) {
                try {
                    // Simulate processing a batch of data
                    List<DataRecord> records = new ArrayList<>();
                    
                    for (int i = 0; i < 10000 && running; i++) {
                        records.add(new DataRecord(
                            "Record-" + i,
                            random.nextDouble() * 1000,
                            random.nextInt(100)
                        ));
                    }
                    
                    // "Process" the data
                    double sum = records.stream()
                        .mapToDouble(r -> r.value)
                        .sum();
                    
                    records.clear();
                    
                    Thread.sleep(500);
                    
                } catch (InterruptedException e) {
                    break;
                }
            }
            
            System.out.println("📊 Data processing workload stopped");
        }
    }
    
    /**
     * CollectionWorkload - Simulates operations on collections.
     */
    static class CollectionWorkload implements Runnable {
        @Override
        public void run() {
            System.out.println("📦 Collection workload started");
            
            while (running) {
                try {
                    // Create and manipulate collections
                    List<Integer> numbers = new ArrayList<>();
                    
                    for (int i = 0; i < 50000 && running; i++) {
                        numbers.add(random.nextInt(1000));
                    }
                    
                    // Sort and search
                    numbers.sort(Integer::compareTo);
                    int target = random.nextInt(1000);
                    boolean found = numbers.contains(target);
                    
                    numbers.clear();
                    
                    Thread.sleep(200);
                    
                } catch (InterruptedException e) {
                    break;
                }
            }
            
            System.out.println("📦 Collection workload stopped");
        }
    }
    
    /**
     * StringWorkload - Simulates string operations.
     * String operations create lots of temporary objects.
     */
    static class StringWorkload implements Runnable {
        @Override
        public void run() {
            System.out.println("📝 String workload started");
            
            while (running) {
                try {
                    // String concatenation creates many temporary objects
                    StringBuilder sb = new StringBuilder();
                    
                    for (int i = 0; i < 10000 && running; i++) {
                        sb.append("String number ").append(i).append(" - ");
                        sb.append(random.nextDouble()).append("\n");
                    }
                    
                    String result = sb.toString();
                    
                    // Simulate processing the string
                    int lineCount = result.split("\n").length;
                    
                    Thread.sleep(300);
                    
                } catch (InterruptedException e) {
                    break;
                }
            }
            
            System.out.println("📝 String workload stopped");
        }
    }
    
    /**
     * Simple data record class for demonstration.
     */
    static class DataRecord {
        String id;
        double value;
        int count;
        
        DataRecord(String id, double value, int count) {
            this.id = id;
            this.value = value;
            this.count = count;
        }
    }
}
