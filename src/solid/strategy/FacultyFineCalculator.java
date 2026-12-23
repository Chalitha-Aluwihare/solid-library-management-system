package solid.strategy;

import solid.interfaces.IFineCalculator;

/**
 * Discounted academic fine policy for faculty members (LKR 20.00/day by default).
 *
 * <p><strong>OCP:</strong> Extends fine calculation behavior via a new strategy implementation
 * rather than adding {@code else if} branches.
 */
public class FacultyFineCalculator implements IFineCalculator {

    public static final double DEFAULT_DAILY_RATE = 20.0;

    private final double dailyRate;

    public FacultyFineCalculator() {
        this(DEFAULT_DAILY_RATE);
    }

    public FacultyFineCalculator(double dailyRate) {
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
        return String.format("Faculty Fine Policy (LKR %.2f/day)", dailyRate);
    }
}
