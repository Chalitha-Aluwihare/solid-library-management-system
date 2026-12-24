package strategy;

import interfaces.FineStrategy;

/** Applies the standard student rate to each overdue day. */
public class StudentFineStrategy implements FineStrategy {
    private static final long RATE_PER_DAY = 50L;

    @Override
    public long calculateFine(long daysLate) {
        if (daysLate <= 0) {
            return 0L;
        }
        return daysLate * RATE_PER_DAY;
    }
}

