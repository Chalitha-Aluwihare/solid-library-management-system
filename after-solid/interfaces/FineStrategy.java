package interfaces;

/** Calculates the fine in whole rupees for a given number of overdue days. */
public interface FineStrategy {
    long calculateFine(long daysLate);
}
