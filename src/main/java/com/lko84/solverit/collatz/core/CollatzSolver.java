package com.lko84.solverit.collatz.core;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.function.Consumer;

public class CollatzSolver {
    private static final Logger log = LogManager.getLogger(CollatzSolver.class);
    private final CollatzCache cache;

    public CollatzSolver(CollatzCache cache) {
        this.cache = cache;
    }

    /**
     * Computes Collatz sequence with streaming output of intermediate values
     * @param start Starting number
     * @param sequenceConsumer Called for each number in the sequence (can be null)
     * @return Result containing step counts
     */
    public CollatzResult solve(final BigUInt start, Consumer<BigUInt> sequenceConsumer) {
        if (sequenceConsumer != null) {
            sequenceConsumer.accept(start);
        }

        // Check cache first
        CollatzCache.CachedResult cached = cache.get(start);
        if (cached != null) {
            log.debug("Cache hit for {}", start);
            return new CollatzResult(start, cached.oddSteps(), cached.evenSteps());
        }

        BigUInt current = start;
        long oddSteps = 0;
        long evenSteps = 0;

        while (!current.isOne()) {
            if (current.isEven()) {
                current = current.divideBy2();
                evenSteps++;
            } else {
                current = current.multiply3Add1();
                oddSteps++;
            }

            if (sequenceConsumer != null) {
                sequenceConsumer.accept(current);
            }

            // Check if we hit a cached value
            CollatzCache.CachedResult midCache = cache.get(current);
            if (midCache != null) {
                oddSteps += midCache.oddSteps();
                evenSteps += midCache.evenSteps();
                break;
            }
        }

        // Cache the result
        cache.put(start, oddSteps, evenSteps);

        return new CollatzResult(start, oddSteps, evenSteps);
    }

    public CollatzResult solve(BigUInt start) {
        return solve(start, null);
    }
}

