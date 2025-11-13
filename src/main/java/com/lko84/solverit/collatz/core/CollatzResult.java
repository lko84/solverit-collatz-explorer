package com.lko84.solverit.collatz.core;

public class CollatzResult {
    private final BigUInt startNumber;
    private final long oddSteps;  // 3k+1 steps
    private final long evenSteps; // k/2 steps
    private final long totalSteps;

    public CollatzResult(BigUInt startNumber, long oddSteps, long evenSteps) {
        this.startNumber = startNumber;
        this.oddSteps = oddSteps;
        this.evenSteps = evenSteps;
        this.totalSteps = oddSteps + evenSteps;
    }

    public BigUInt getStartNumber() {
        return startNumber;
    }

    public long getOddSteps() {
        return oddSteps;
    }

    public long getEvenSteps() {
        return evenSteps;
    }

    public long getTotalSteps() {
        return totalSteps;
    }

    @Override
    public String toString() {
        return String.format("Number: %s | 3k+1 steps: %d | k/2 steps: %d | Total: %d",
                startNumber, oddSteps, evenSteps, totalSteps);
    }
}