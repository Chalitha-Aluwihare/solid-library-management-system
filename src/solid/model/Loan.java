package solid.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Domain entity representing a single book checkout transaction between a {@link BorrowingMember}
 * and a {@link Book}.
 *
 * <p><strong>SRP:</strong> Tracks loan lifecycle dates, return state, and assessed fine amount.
 * Fine calculation rules themselves are delegated to {@code IFineCalculator} strategies.
 */
public class Loan {

    private final String loanId;
    private final Book book;
    private final BorrowingMember member;
    private final LocalDate borrowDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;
    private double fineAmount;

    public Loan(
            String loanId,
            Book book,
            BorrowingMember member,
            LocalDate borrowDate,
            LocalDate dueDate) {
        if (loanId == null || loanId.trim().isEmpty()) {
            throw new IllegalArgumentException("Loan ID must not be blank.");
        }
        if (book == null) {
            throw new IllegalArgumentException("Book must not be null.");
        }
        if (member == null) {
            throw new IllegalArgumentException("BorrowingMember must not be null.");
        }
        if (borrowDate == null || dueDate == null) {
            throw new IllegalArgumentException("Borrow and due dates must not be null.");
        }
        if (dueDate.isBefore(borrowDate)) {
            throw new IllegalArgumentException("Due date cannot be before borrow date.");
        }
        this.loanId = loanId.trim();
        this.book = book;
        this.member = member;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
    }

    public String getLoanId() {
        return loanId;
    }

    public Book getBook() {
        return book;
    }

    public BorrowingMember getMember() {
        return member;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public double getFineAmount() {
        return fineAmount;
    }

    public boolean isReturned() {
        return returnDate != null;
    }

    /**
     * Computes overdue days relative to {@code asOfDate}, returning {@code 0} when on time or early.
     */
    public long getOverdueDays(LocalDate asOfDate) {
        if (asOfDate == null) {
            throw new IllegalArgumentException("Reference date must not be null.");
        }
        long days = ChronoUnit.DAYS.between(dueDate, asOfDate);
        return Math.max(0L, days);
    }

    /**
     * Marks this loan as returned with the calculated fine. Prevents duplicate returns.
     */
    public void completeReturn(LocalDate returnDate, double fineAmount) {
        if (isReturned()) {
            throw new IllegalStateException("Loan is already returned: " + loanId);
        }
        if (returnDate == null) {
            throw new IllegalArgumentException("Return date must not be null.");
        }
        if (returnDate.isBefore(borrowDate)) {
            throw new IllegalArgumentException("Return date cannot be before borrow date.");
        }
        if (fineAmount < 0.0) {
            throw new IllegalArgumentException("Fine amount cannot be negative.");
        }
        this.returnDate = returnDate;
        this.fineAmount = fineAmount;
    }

    @Override
    public String toString() {
        String status = isReturned()
                ? String.format("Returned %s (Fine: LKR %.2f)", returnDate, fineAmount)
                : "Active (Due: " + dueDate + ")";
        return String.format("%s | %s -> %s | %s",
                loanId, member.getName(), book.getTitle(), status);
    }
}
