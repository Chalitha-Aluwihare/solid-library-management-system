package strategy;

import interfaces.FineStrategy;

//Overdue fine strategy that deducts a grace period before charging daily fines.

public class GracePeriodFineStrategy implements FineStrategy {
    private final long graceDays;
    private final long ratePerDay;

    public GracePeriodFineStrategy(long graceDays, long ratePerDay) {
        if (graceDays < 0) {
            throw new IllegalArgumentException("Grace days cannot be negative.");
        }
        if (ratePerDay < 0) {
            throw new IllegalArgumentException("Rate per day cannot be negative.");
        }
        this.graceDays = graceDays;
        this.ratePerDay = ratePerDay;
    }

    @Override
    public long calculateFine(long daysLate) {
        if (daysLate <= 0) {
            return 0L;
        }
        long chargeableDays = Math.max(0L, daysLate - graceDays);
        return chargeableDays * ratePerDay;
    }
}

