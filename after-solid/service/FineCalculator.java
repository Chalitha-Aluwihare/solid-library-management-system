package service;

import interfaces.FineStrategy;

//OCP context class that delegates overdue fine calculation to an injected FineStrategy.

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
