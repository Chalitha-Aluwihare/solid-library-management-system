package strategy;

import interfaces.FineStrategy;

//Standard overdue fine strategy for students without grace period.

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

