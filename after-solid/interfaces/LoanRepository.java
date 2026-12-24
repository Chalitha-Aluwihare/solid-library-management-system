package interfaces;

import model.Loan;

import java.util.List;

/** Stores and retrieves loans without exposing the storage technology. */
public interface LoanRepository {
    String nextId();

    void save(Loan loan);

    /** Returns null when no loan has this ID. */
    Loan findById(String loanId);

    /** Returns null when the copy is not on loan. */
    Loan findActiveByIsbn(String isbn);

    List<Loan> findByMember(String memberId);
}
