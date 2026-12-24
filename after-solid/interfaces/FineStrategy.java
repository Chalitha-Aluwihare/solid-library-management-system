package interfaces;

// OCP strategy interface for calculating overdue library fines.

public interface FineStrategy {
    long calculateFine(long daysLate);
}
