package solid.model;

/**
 * Abstract subtype of {@link Member} representing patrons permitted to borrow books.
 *
 * <p><strong>LSP:</strong> Any subclass ({@link StudentMember}, {@link FacultyMember}) can be
 * substituted anywhere a {@code BorrowingMember} is expected without throwing
 * {@link UnsupportedOperationException}.
 */
public abstract class BorrowingMember extends Member {

    private final int borrowLimit;
    private final int loanDurationDays;
    private int activeLoanCount;

    protected BorrowingMember(
            String memberId,
            String name,
            String email,
            String phone,
            int borrowLimit,
            int loanDurationDays) {
        super(memberId, name, email, phone);
        if (borrowLimit <= 0) {
            throw new IllegalArgumentException("Borrow limit must be positive.");
        }
        if (loanDurationDays <= 0) {
            throw new IllegalArgumentException("Loan duration must be positive.");
        }
        this.borrowLimit = borrowLimit;
        this.loanDurationDays = loanDurationDays;
        this.activeLoanCount = 0;
    }

    public int getBorrowLimit() {
        return borrowLimit;
    }

    public int getLoanDurationDays() {
        return loanDurationDays;
    }

    public int getActiveLoanCount() {
        return activeLoanCount;
    }

    /**
     * Checks whether this member is currently below their maximum concurrent loan quota.
     */
    public boolean canBorrow() {
        return activeLoanCount < borrowLimit;
    }

    /**
     * Increments the member's active loan counter when a checkout succeeds.
     */
    public void incrementActiveLoans() {
        if (!canBorrow()) {
            throw new IllegalStateException(
                    String.format("%s has reached the borrow limit (%d/%d).",
                            getName(), activeLoanCount, borrowLimit));
        }
        activeLoanCount++;
    }

    /**
     * Decrements the member's active loan counter when a book is returned.
     */
    public void decrementActiveLoans() {
        if (activeLoanCount == 0) {
            throw new IllegalStateException(
                    "Cannot decrement active loans below zero for member: " + getMemberId());
        }
        activeLoanCount--;
    }
}
