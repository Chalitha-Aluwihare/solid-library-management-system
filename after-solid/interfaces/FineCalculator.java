package interfaces;

/**
 * ISP — Segregated fine calculation contract extracted from {@code LibraryOperations}.
 */
public interface FineCalculator {
    long calculateFine(String memberType, long daysLate, boolean gracePeriod);
}
