package strategy;

import interfaces.FineCalculator;

/**
 * Default fine calculator implementing the segregated {@link FineCalculator} interface.
 *
 * <p>Preserves the exact Group 16 baseline rates (Student LKR 50/day with optional 3-day grace
 * period, Faculty LKR 20/day).
 */
public class DefaultFineCalculator implements FineCalculator {

    @Override
    public long calculateFine(String memberType, long daysLate, boolean gracePeriod) {
        if (daysLate <= 0) {
            return 0;
        }
        if (memberType.equals("FACULTY")) {
            return daysLate * 20;
        }
        if (memberType.equals("STUDENT")) {
            long chargeableDays = gracePeriod ? Math.max(0, daysLate - 3) : daysLate;
            return chargeableDays * 50;
        }
        throw new IllegalArgumentException("Unknown borrower type: " + memberType);
    }
}
