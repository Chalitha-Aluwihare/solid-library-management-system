package strategy;

import interfaces.FineStrategy;

//Overdue fine strategy for faculty members.

public class FacultyFineStrategy implements FineStrategy {
    private static final long RATE_PER_DAY = 20L;

    @Override
    public long calculateFine(long daysLate) {
        if (daysLate <= 0) {
            return 0L;
        }
        return daysLate * RATE_PER_DAY;
    }
}

