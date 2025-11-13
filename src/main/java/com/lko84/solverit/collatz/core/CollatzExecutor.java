package com.lko84.solverit.collatz.core;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.function.Consumer;

public class CollatzExecutor {
    private static final Logger log = LogManager.getLogger(CollatzExecutor.class);
    private final ExecutorService executor;
    private final CollatzSolver solver;
    private final int poolSize;

    public CollatzExecutor(CollatzCache cache, int poolSize) {
        this.poolSize = poolSize;
        this.executor = Executors.newFixedThreadPool(poolSize);
        this.solver = new CollatzSolver(cache);
        log.info("Initialized executor with pool size: {}", poolSize);
    }

    public CollatzExecutor(CollatzCache cache) {
        this(cache, Runtime.getRuntime().availableProcessors());
    }

    public CompletableFuture<List<CollatzResult>> solveRange(
            BigUInt start,
            BigUInt end,
            Consumer<BigUInt> progressConsumer,
            Consumer<CollatzResult> resultConsumer
    ) throws InterruptedException {

        log.info("Processing range [{}, {}] with {} threads", start, end, poolSize);

        List<CompletableFuture<CollatzResult>> futures = new ArrayList<>();

        for (BigUInt i = start; i.compareTo(end) <= 0; i = i.add(BigUInt.ONE)) {
            final BigUInt current = i;
            futures.add(CompletableFuture.supplyAsync(() -> {
                CollatzResult result = solver.solve(current, progressConsumer);
                if (resultConsumer != null) resultConsumer.accept(result);
                return result;
            }, executor));
        }

        return CompletableFuture
                .allOf(futures.toArray(new CompletableFuture[0]))
                .thenApply(v -> futures.stream()
                        .map(CompletableFuture::join)
                        .toList());

    }

    public void shutdown() {
        log.info("Shutting down executor");
        executor.shutdown();
        try {
            if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
