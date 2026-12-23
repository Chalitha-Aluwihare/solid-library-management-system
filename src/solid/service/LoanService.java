package solid.service;

import solid.interfaces.IFineCalculator;
import solid.interfaces.ILoanProcessor;
import solid.interfaces.ILoanRepository;
import solid.interfaces.INotificationSender;
import solid.model.Book;
import solid.model.BorrowingMember;
import solid.model.Loan;
import solid.repo.IBookRepository;
import solid.repo.IMemberRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * High-level coordinator for borrowing and returning books.
 *
 * <p><strong>SRP:</strong> Orchestrates loan lifecycle rules only; delegates storage, fine math,
 * and patron notifications to injected collaborators.<br>
 * <strong>OCP:</strong> New fine policies or notification channels work immediately with zero
 * edits to this class.<br>
 * <strong>LSP:</strong> Operates on {@link BorrowingMember}, guaranteeing every passed member
 * legally supports borrowing at compile time.<br>
 * <strong>ISP:</strong> Implements {@link ILoanProcessor} only.<br>
 * <strong>DIP:</strong> Depends strictly on five interfaces injected via the constructor.
 */
public class LoanService implements ILoanProcessor {

    private final IBookRepository bookRepository;
    private final IMemberRepository memberRepository;
    private final ILoanRepository loanRepository;
    private IFineCalculator fineCalculator;
    private INotificationSender notificationSender;
    private int loanSequence = 1;

    public LoanService(
            IBookRepository bookRepository,
            IMemberRepository memberRepository,
            ILoanRepository loanRepository,
            IFineCalculator fineCalculator,
            INotificationSender notificationSender) {
        this.bookRepository = Objects.requireNonNull(bookRepository, "IBookRepository must not be null.");
        this.memberRepository = Objects.requireNonNull(memberRepository, "IMemberRepository must not be null.");
        this.loanRepository = Objects.requireNonNull(loanRepository, "ILoanRepository must not be null.");
        this.fineCalculator = Objects.requireNonNull(fineCalculator, "IFineCalculator must not be null.");
        this.notificationSender = Objects.requireNonNull(notificationSender, "INotificationSender must not be null.");
    }

    /**
     * Replaces the active fine calculation strategy at runtime without modifying {@code LoanService}.
     */
    public void setFineCalculator(IFineCalculator fineCalculator) {
        this.fineCalculator = Objects.requireNonNull(fineCalculator, "IFineCalculator must not be null.");
    }

    /**
     * Replaces the active notification delivery strategy at runtime without modifying {@code LoanService}.
     */
    public void setNotificationSender(INotificationSender notificationSender) {
        this.notificationSender = Objects.requireNonNull(
                notificationSender, "INotificationSender must not be null.");
    }

    public IFineCalculator getFineCalculator() {
        return fineCalculator;
    }

    public INotificationSender getNotificationSender() {
        return notificationSender;
    }

    @Override
    public Loan borrowBook(BorrowingMember member, Book book, LocalDate borrowDate) {
        Objects.requireNonNull(member, "BorrowingMember must not be null.");
        Objects.requireNonNull(book, "Book must not be null.");
        Objects.requireNonNull(borrowDate, "Borrow date must not be null.");

        // Ensure both the member and book are persisted in the configured repositories.
        if (!memberRepository.findById(member.getMemberId()).isPresent()) {
            throw new IllegalArgumentException("Member is not registered: " + member.getMemberId());
        }
        if (!bookRepository.findByIsbn(book.getIsbn()).isPresent()) {
            throw new IllegalArgumentException("Book is not in catalog: " + book.getIsbn());
        }
        if (!book.isAvailable()) {
            throw new IllegalStateException("Book is currently unavailable: " + book.getTitle());
        }
        if (!member.canBorrow()) {
            throw new IllegalStateException(
                    String.format("%s (%s) has reached their borrowing limit (%d/%d).",
                            member.getName(),
                            member.getMemberType(),
                            member.getActiveLoanCount(),
                            member.getBorrowLimit()));
        }

        // Runtime flow: reserve book -> update member quota -> persist loan -> notify patron.
        String loanId = String.format("LN-%03d", loanSequence++);
        LocalDate dueDate = borrowDate.plusDays(member.getLoanDurationDays());
        Loan loan = new Loan(loanId, book, member, borrowDate, dueDate);

        book.markAsBorrowed();
        member.incrementActiveLoans();
        loanRepository.save(loan);

        String message = String.format(
                "Loan %s confirmed: '%s' due on %s.",
                loanId, book.getTitle(), dueDate);
        notificationSender.sendNotification(member, message);
        return loan;
    }

    @Override
    public Loan returnBook(String loanId, LocalDate returnDate) {
        if (loanId == null || loanId.trim().isEmpty()) {
            throw new IllegalArgumentException("Loan ID must not be blank.");
        }
        Objects.requireNonNull(returnDate, "Return date must not be null.");

        Loan loan = loanRepository.findById(loanId.trim())
                .orElseThrow(() -> new IllegalArgumentException("Loan not found: " + loanId.trim()));

        if (loan.isReturned()) {
            throw new IllegalStateException("Loan has already been returned: " + loan.getLoanId());
        }

        // Runtime flow: compute overdue days -> delegate fine calculation -> release book & quota -> notify.
        long overdueDays = loan.getOverdueDays(returnDate);
        double fine = fineCalculator.calculateFine(overdueDays);

        loan.completeReturn(returnDate, fine);
        loan.getBook().markAsReturned();
        loan.getMember().decrementActiveLoans();

        String message = String.format(
                "Loan %s returned (%d overdue day(s)). Policy: %s | Fine: LKR %.2f.",
                loan.getLoanId(), overdueDays, fineCalculator.getPolicyName(), fine);
        notificationSender.sendNotification(loan.getMember(), message);
        return loan;
    }

    @Override
    public List<Loan> getActiveLoans() {
        return loanRepository.findActiveLoans();
    }

    @Override
    public List<Loan> getAllLoans() {
        return loanRepository.findAll();
    }
}
