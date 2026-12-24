package interfaces;

import model.Loan;

import java.time.LocalDate;
import java.util.List;

/**
 * ISP — Segregated lending contract extracted from {@code LibraryOperations}.
 *
 * <p>Circulation desks depend only on issuing, returning, and checking active loans/history.
 */
public interface LendingOperations {
    String borrowItem(String memberId, String isbn, LocalDate date, boolean gracePeriod);

    long returnItem(String memberId, String loanId, LocalDate date);

    List<Loan> getLoanHistory(String memberId);

    int activeCount(String memberId);
}
