package com.jvminsights;

import com.jvminsights.gui.PerformanceMonitorGUI;
import org.apache.commons.cli.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * JVMProfilerMain - Main entry point for the JVM Performance Profiler application.
 * 
 * This class handles:
 * - Command-line argument parsing
 * - Application mode selection (GUI vs CLI)
 * - Initial setup and configuration
 * - Error handling and logging
 * 
 * Usage Examples:
 * 
 * 1. Launch GUI (default):
 *    java -jar jvm-profiler.jar
 * 
 * 2. Launch GUI explicitly:
 *    java -jar jvm-profiler.jar --gui
 * 
 * 3. CLI mode with custom duration:
 *    java -jar jvm-profiler.jar --cli --duration 300 --interval 5 --output report.html
 * 
 * 4. Show help:
 *    java -jar jvm-profiler.jar --help
 * 
 * Why Two Modes?
 * - GUI: Interactive monitoring, real-time visualization, ideal for development
 * - CLI: Headless monitoring, automated scripts, production monitoring
 * 
 * @author JVM Insights Team
 * @version 1.0.0
 */
public class JVMProfilerMain {
    
    private static final Logger logger = LogManager.getLogger(JVMProfilerMain.class);
    
    // Application version
    private static final String VERSION = "1.0.0";
    
    /**
     * Main method - Application entry point.
     * 
     * @param args Command-line arguments
     */
    public static void main(String[] args) {
        try {
            // Print banner
            printBanner();
            
            // Parse command-line arguments
            CommandLine cmd = parseArguments(args);
            
            // Determine mode and launch
            if (cmd.hasOption("help")) {
                printHelp();
            } else if (cmd.hasOption("version")) {
                printVersion();
            } else if (cmd.hasOption("cli")) {
                // Launch in CLI mode
                launchCliMode(cmd);
            } else {
                // Launch GUI mode (default)
                launchGuiMode();
            }
            
        } catch (ParseException e) {
            logger.error("Error parsing command-line arguments", e);
            System.err.println("Error: " + e.getMessage());
            printHelp();
            System.exit(1);
        } catch (Exception e) {
            logger.error("Fatal error starting application", e);
            System.err.println("Fatal error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
    
    /**
     * Print application banner/logo.
     */
    private static void printBanner() {
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║                                                              ║");
        System.out.println("║       ██╗██╗   ██╗███╗   ███╗                               ║");
        System.out.println("║       ██║██║   ██║████╗ ████║                               ║");
        System.out.println("║       ██║██║   ██║██╔████╔██║                               ║");
        System.out.println("║  ██   ██║╚██╗ ██╔╝██║╚██╔╝██║                               ║");
        System.out.println("║  ╚█████╔╝ ╚████╔╝ ██║ ╚═╝ ██║                               ║");
        System.out.println("║   ╚════╝   ╚═══╝  ╚═╝     ╚═╝                               ║");
        System.out.println("║                                                              ║");
        System.out.println("║     Performance Profiler & Monitoring System v" + VERSION + "           ║");
        System.out.println("║     Real-time JVM Performance Analysis & Optimization       ║");
        System.out.println("║                                                              ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        System.out.println();
    }
    
    /**
     * Parse command-line arguments.
     * 
     * @param args Command-line arguments
     * @return Parsed CommandLine object
     * @throws ParseException If parsing fails
     */
    private static CommandLine parseArguments(String[] args) throws ParseException {
        Options options = new Options();
        
        // Mode options
        options.addOption("g", "gui", false, "Launch GUI mode (default)");
        options.addOption("c", "cli", false, "Launch CLI mode for headless monitoring");
        
        // CLI-specific options
        options.addOption("d", "duration", true, "Monitoring duration in seconds (CLI mode, default: 60)");
        options.addOption("i", "interval", true, "Sampling interval in seconds (CLI mode, default: 5)");
        options.addOption("o", "output", true, "Output report file path (CLI mode, default: report.html)");
        
        // General options
        options.addOption("h", "help", false, "Show help message");
        options.addOption("v", "version", false, "Show version information");
        
        // Parse arguments
        CommandLineParser parser = new DefaultParser();
        return parser.parse(options, args);
    }
    
    /**
     * Print help message with usage examples.
     */
    private static void printHelp() {
        System.out.println("JVM Performance Profiler - Help");
        System.out.println("================================\n");
        
        System.out.println("USAGE:");
        System.out.println("  java -jar jvm-profiler.jar [OPTIONS]\n");
        
        System.out.println("OPTIONS:");
        System.out.println("  -g, --gui              Launch GUI mode (default)");
        System.out.println("  -c, --cli              Launch CLI mode for headless monitoring");
        System.out.println("  -d, --duration <sec>   Monitoring duration in seconds (CLI mode)");
        System.out.println("  -i, --interval <sec>   Sampling interval in seconds (CLI mode)");
        System.out.println("  -o, --output <file>    Output report file path (CLI mode)");
        System.out.println("  -h, --help             Show this help message");
        System.out.println("  -v, --version          Show version information\n");
        
        System.out.println("EXAMPLES:");
        System.out.println("  # Launch GUI (interactive monitoring)");
        System.out.println("  java -jar jvm-profiler.jar\n");
        
        System.out.println("  # CLI monitoring for 5 minutes, sample every 10 seconds");
        System.out.println("  java -jar jvm-profiler.jar --cli --duration 300 --interval 10 --output my-report.html\n");
        
        System.out.println("  # Quick 1-minute monitoring");
        System.out.println("  java -jar jvm-profiler.jar --cli --duration 60\n");
        
        System.out.println("FEATURES:");
        System.out.println("  ✓ Real-time JVM metrics monitoring (heap, CPU, threads, GC)");
        System.out.println("  ✓ Garbage collection analysis and optimization recommendations");
        System.out.println("  ✓ Memory leak detection");
        System.out.println("  ✓ Interactive charts and visualizations (GUI mode)");
        System.out.println("  ✓ Comprehensive HTML reports with performance insights");
        System.out.println("  ✓ Automated monitoring via CLI for production environments\n");
        
        System.out.println("For more information, visit: https://github.com/yourusername/jvm-profiler");
    }
    
    /**
     * Print version information.
     */
    private static void printVersion() {
        System.out.println("JVM Performance Profiler");
        System.out.println("Version: " + VERSION);
        System.out.println("Java Version: " + System.getProperty("java.version"));
        System.out.println("JVM: " + System.getProperty("java.vm.name") + " " + System.getProperty("java.vm.version"));
        System.out.println("OS: " + System.getProperty("os.name") + " " + System.getProperty("os.version"));
    }
    
    /**
     * Launch the application in GUI mode.
     * This is the default mode for interactive monitoring.
     */
    private static void launchGuiMode() {
        logger.info("Launching GUI mode");
        System.out.println("🚀 Launching Performance Monitor GUI...\n");
        
        // Set system look and feel for better appearance
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            logger.debug("System look and feel applied");
        } catch (Exception e) {
            logger.warn("Could not set system look and feel, using default", e);
        }
        
        // Launch GUI on Event Dispatch Thread (EDT)
        // This is required for Swing to ensure thread safety
        SwingUtilities.invokeLater(() -> {
            try {
                new PerformanceMonitorGUI();
                logger.info("GUI launched successfully");
            } catch (Exception e) {
                logger.error("Error launching GUI", e);
                System.err.println("Error launching GUI: " + e.getMessage());
                e.printStackTrace();
                System.exit(1);
            }
        });
    }
    
    /**
     * Launch the application in CLI mode for headless monitoring.
     * This mode is ideal for:
     * - Automated monitoring scripts
     * - Production environments without GUI
     * - Scheduled monitoring tasks
     * - Integration with CI/CD pipelines
     * 
     * @param cmd Parsed command-line arguments
     */
    private static void launchCliMode(CommandLine cmd) {
        logger.info("Launching CLI mode");
        
        // Parse CLI-specific options with defaults
        int duration = Integer.parseInt(cmd.getOptionValue("duration", "60")); // Default: 60 seconds
        int interval = Integer.parseInt(cmd.getOptionValue("interval", "5"));  // Default: 5 seconds
        String outputFile = cmd.getOptionValue("output", "jvm-performance-report.html");
        
        System.out.println("📊 Starting CLI Monitoring");
        System.out.println("   Duration: " + duration + " seconds");
        System.out.println("   Interval: " + interval + " seconds");
        System.out.println("   Output: " + outputFile);
        System.out.println();
        
        try {
            // Create and run CLI monitor
            com.jvminsights.cli.CLIMonitor cliMonitor = 
                new com.jvminsights.cli.CLIMonitor(duration, interval, outputFile);
            
            cliMonitor.start();
            
            logger.info("CLI monitoring completed successfully");
            System.out.println("\n✅ Monitoring completed successfully!");
            System.out.println("📄 Report generated: " + outputFile);
            
        } catch (Exception e) {
            logger.error("Error during CLI monitoring", e);
            System.err.println("❌ Error during monitoring: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
    
    /**
     * Print JVM configuration information.
     * Useful for debugging and understanding the monitoring environment.
     */
    private static void printJvmInfo() {
        System.out.println("JVM CONFIGURATION:");
        System.out.println("  Java Version: " + System.getProperty("java.version"));
        System.out.println("  Java Vendor: " + System.getProperty("java.vendor"));
        System.out.println("  JVM Name: " + System.getProperty("java.vm.name"));
        System.out.println("  JVM Version: " + System.getProperty("java.vm.version"));
        System.out.println("  OS: " + System.getProperty("os.name") + " " + System.getProperty("os.version"));
        System.out.println("  Architecture: " + System.getProperty("os.arch"));
        
        // Get heap size info
        Runtime runtime = Runtime.getRuntime();
        long maxMemory = runtime.maxMemory();
        long totalMemory = runtime.totalMemory();
        
        System.out.println("  Max Heap: " + (maxMemory / 1024 / 1024) + " MB");
        System.out.println("  Total Heap: " + (totalMemory / 1024 / 1024) + " MB");
        System.out.println();
    }
}
