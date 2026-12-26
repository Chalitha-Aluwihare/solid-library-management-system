package service;
import interfaces.FineStrategy;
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
