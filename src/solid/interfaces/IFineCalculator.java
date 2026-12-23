package solid.interfaces;

/**
 * Strategy interface for calculating overdue fines.
 *
 * <p><strong>OCP &amp; DIP:</strong> New fine policies are added by implementing this interface
 * rather than editing {@code if/else} chains inside {@code LoanService}.
 */
public interface IFineCalculator {
    double calculateFine(long overdueDays);

    String getPolicyName();
}
