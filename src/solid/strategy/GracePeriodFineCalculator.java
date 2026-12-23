package solid.strategy;

import solid.interfaces.IFineCalculator;

/**
 * Overdue fine policy offering a penalty-free grace window (3 days by default) before charging a
 * daily rate (LKR 50.00/day by default) for each additional overdue day.
 *
 * <p><strong>OCP:</strong> Demonstrates introducing a completely new fine formula with zero edits
 * to existing services or calculators.
 */
public class GracePeriodFineCalculator implements IFineCalculator {

    public static final int DEFAULT_GRACE_DAYS = 3;
    public static final double DEFAULT_DAILY_RATE = 50.0;

    private final int graceDays;
    private final double dailyRate;

    public GracePeriodFineCalculator() {
        this(DEFAULT_GRACE_DAYS, DEFAULT_DAILY_RATE);
    }

    public GracePeriodFineCalculator(int graceDays, double dailyRate) {
        if (graceDays < 0) {
            throw new IllegalArgumentException("Grace days cannot be negative.");
        }
        if (dailyRate < 0.0) {
            throw new IllegalArgumentException("Daily rate cannot be negative.");
        }
        this.graceDays = graceDays;
        this.dailyRate = dailyRate;
    }

    @Override
    public double calculateFine(long overdueDays) {
        long chargeableDays = overdueDays - graceDays;
        if (chargeableDays <= 0L) {
            return 0.0;
        }
        return chargeableDays * dailyRate;
    }

    @Override
    public String getPolicyName() {
        return String.format("Grace Period Fine Policy (%d days free, then LKR %.2f/day)",
                graceDays, dailyRate);
    }
}
