package interfaces;

/**
 * ISP — Segregated reservation contract extracted from {@code LibraryOperations}.
 */
public interface ReservationOperations {
    void reserveItem(String memberId, String isbn);
}
