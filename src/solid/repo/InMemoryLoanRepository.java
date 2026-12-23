package solid.repo;

import solid.interfaces.ILoanRepository;
import solid.model.Loan;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory implementation of {@link ILoanRepository} preserving insertion order.
 *
 * <p><strong>DIP:</strong> Can be swapped for a database-backed repository at any time by passing a
 * different {@link ILoanRepository} into {@code LoanService}'s constructor.
 */
public class InMemoryLoanRepository implements ILoanRepository {

    private final Map<String, Loan> loans = new LinkedHashMap<String, Loan>();

    @Override
    public void save(Loan loan) {
        if (loan == null) {
            throw new IllegalArgumentException("Loan must not be null.");
        }
        loans.put(loan.getLoanId(), loan);
    }

    @Override
    public Optional<Loan> findById(String loanId) {
        if (loanId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(loans.get(loanId.trim()));
    }

    @Override
    public List<Loan> findAll() {
        return Collections.unmodifiableList(new ArrayList<Loan>(loans.values()));
    }

    @Override
    public List<Loan> findActiveLoans() {
        List<Loan> active = new ArrayList<Loan>();
        for (Loan loan : loans.values()) {
            if (!loan.isReturned()) {
                active.add(loan);
            }
        }
        return Collections.unmodifiableList(active);
    }

    @Override
    public List<Loan> findByMemberId(String memberId) {
        List<Loan> matches = new ArrayList<Loan>();
        if (memberId == null) {
            return Collections.unmodifiableList(matches);
        }
        String trimmedId = memberId.trim();
        for (Loan loan : loans.values()) {
            if (loan.getMember().getMemberId().equals(trimmedId)) {
                matches.add(loan);
            }
        }
        return Collections.unmodifiableList(matches);
    }
}
