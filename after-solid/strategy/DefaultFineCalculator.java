package strategy;

import interfaces.FineCalculator;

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
