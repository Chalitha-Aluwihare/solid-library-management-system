package solid.interfaces;

import solid.model.Loan;

import java.util.List;
import java.util.Optional;

/**
 * Persistence abstraction for storing and querying {@link Loan} records.
 *
 * <p><strong>DIP:</strong> Decouples {@code LoanService} from concrete storage mechanisms such as
 * {@code InMemoryLoanRepository} or a future SQL/NoSQL implementation.
 */
public interface ILoanRepository {
    void save(Loan loan);

    Optional<Loan> findById(String loanId);

    List<Loan> findAll();

    List<Loan> findActiveLoans();

    List<Loan> findByMemberId(String memberId);
}
