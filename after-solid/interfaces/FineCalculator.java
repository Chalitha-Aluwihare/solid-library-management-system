package interfaces;

public interface FineCalculator {
    long calculateFine(String memberType, long daysLate, boolean gracePeriod);
}
