package solid.strategy;

import solid.interfaces.IFineCalculator;

/**
 * Default overdue fine policy charging a flat daily rate (LKR 50.00/day by default).
 *
 * <p><strong>OCP:</strong> Encapsulates one pricing rule in its own class without modifying
 * {@code LoanService}.
 */
public class StandardFineCalculator implements IFineCalculator {

    public static final double DEFAULT_DAILY_RATE = 50.0;

    private final double dailyRate;

    public StandardFineCalculator() {
        this(DEFAULT_DAILY_RATE);
    }

    public StandardFineCalculator(double dailyRate) {
        if (dailyRate < 0.0) {
            throw new IllegalArgumentException("Daily rate cannot be negative.");
        }
        this.dailyRate = dailyRate;
    }

    @Override
    public double calculateFine(long overdueDays) {
        if (overdueDays <= 0L) {
            return 0.0;
        }
        return overdueDays * dailyRate;
    }

    @Override
    public String getPolicyName() {
        return String.format("Standard Fine Policy (LKR %.2f/day)", dailyRate);
    }
}
