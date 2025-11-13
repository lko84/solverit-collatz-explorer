package com.lko84.solverit.collatz.cli;

import com.lko84.solverit.collatz.core.BigUInt;
import com.lko84.solverit.collatz.core.CollatzCache;
import com.lko84.solverit.collatz.core.CollatzExecutor;
import com.lko84.solverit.collatz.core.CollatzResult;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.config.Configurator;

import java.util.Comparator;
import java.util.List;

public class CollatzCLI {
    private static final Logger log = LogManager.getLogger(CollatzCLI.class);

    private final CollatzCache cache;
    private final CollatzExecutor executor;

    public CollatzCLI() {
        this.cache = new CollatzCache();
        this.executor = new CollatzExecutor(cache);
        Runtime.getRuntime().addShutdownHook(new Thread(this::shutdown));
    }

    public static void main(String[] args) {
        CollatzCLI cli = new CollatzCLI();
        Configurator.setRootLevel(Level.ERROR);
        cli.execute(args);
    }

    private void execute(String[] args) {
        if (args.length == 0 || args[0].equals("--help") || args[0].equals("-h")) {
            printUsage();
            System.exit(0);
        }

        String command = args[0];

        try {
            switch (command) {
                case "--cli" -> runRange(args);
                case "--stats" -> runStats();
                case "--cache" -> handleCacheCommand(args);
                default -> {
                    System.err.println("Unknown command: " + command);
                    printUsage();
                    System.exit(1);
                }
            }
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            log.error("CLI error", e);
            System.exit(1);
        }
    }

    private void runRange(String[] args) throws Exception {
        if (args.length < 2) {
            System.err.println("Usage: collatz --cli <start> [end]");
            System.exit(1);
        }

        BigUInt start = BigUInt.parseString(args[1]);
        BigUInt end = args.length > 2 ? BigUInt.parseString(args[2]) : start;

        System.out.printf("Processing range [%s, %s]%n", start, end);

        long startTime = System.currentTimeMillis();

        executor.solveRange(start, end,
                n -> {}, // progress callback
                r -> {
                    System.out.println(r.toString());
                }
        ).thenAccept(results -> {
            long duration = System.currentTimeMillis() - startTime;
            System.out.println();
            System.out.printf("Processed %d numbers in %d ms%n", results.size(), duration);
        }).join();
    }

    private void runStats() {
        System.out.printf("Cache entries: %d%n", cache.size());
    }

    private void handleCacheCommand(String[] args) {
        if (args.length < 2) {
            System.err.println("Usage: collatz --cache <save|clear>");
            System.exit(1);
        }

        switch (args[1]) {
            case "save" -> {
                cache.saveCache();
                System.out.println("Cache saved.");
            }
            case "clear" -> {
                cache.clear();
                System.out.println("Cache cleared.");
            }
            default -> {
                System.err.println("Unknown cache command: " + args[1]);
                System.exit(1);
            }
        }
    }

    private void printProgress(long current, long total) {
        int percentage = (int) ((current * 100) / total);
        System.out.printf("\rProgress: %3d%% (%d/%d)", percentage, current, total);
    }

    private void printUsage() {
        System.out.println("""
                Collatz Conjecture Solver - CLI
                Usage:
                  collatz --cli <start> [end]         Calculate
                  collatz --stats                     Show cache statistics
                  collatz --cache <save|clear>        Manage cache
                  collatz -h | --help                 Show this help
                """);
    }

    private void shutdown() {
        log.info("Shutting down CLI");
        executor.shutdown();
        cache.saveCache();
    }
}
