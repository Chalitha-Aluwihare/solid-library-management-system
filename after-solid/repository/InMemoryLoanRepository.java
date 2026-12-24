package repository;

import interfaces.LoanRepository;
import model.Loan;
import repo.LibraryDatabase;

import java.util.ArrayList;
import java.util.List;

/** Keeps loans in the shared in-memory database so reports see the same records. */
public class InMemoryLoanRepository implements LoanRepository {
    private final LibraryDatabase db;

    public InMemoryLoanRepository(LibraryDatabase db) {
        this.db = db;
    }

    @Override
    public String nextId() {
        return String.format("LN-%03d", db.getLoans().size() + 1);
    }

    @Override
    public void save(Loan loan) {
        db.getLoans().put(loan.getId(), loan);
    }

    @Override
    public Loan findById(String loanId) {
        return db.getLoans().get(loanId);
    }

    @Override
    public Loan findActiveByIsbn(String isbn) {
        for (Loan loan : db.getLoans().values()) {
            if (loan.getBook().getIsbn().equals(isbn) && !loan.isReturned()) {
                return loan;
            }
        }
        return null;
    }

    @Override
    public List<Loan> findByMember(String memberId) {
        List<Loan> history = new ArrayList<>();
        for (Loan loan : db.getLoans().values()) {
            if (loan.getMember().getId().equals(memberId)) {
                history.add(loan);
            }
        }
        return history;
    }
}
