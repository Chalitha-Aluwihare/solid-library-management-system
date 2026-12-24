package service;

import interfaces.FineStrategy;

/** Applies the configured fine strategy to the overdue days. */
public class FineCalculator {
    private final FineStrategy strategy;

    public FineCalculator(FineStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("FineStrategy must not be null.");
        }
        this.strategy = strategy;
    }

    public long calculate(long daysLate) {
        return strategy.calculateFine(daysLate);
    }
}
