package service;

import interfaces.Borrowable;
import interfaces.CatalogueOperations;
import interfaces.LendingOperations;
import interfaces.LoanRepository;
import interfaces.MemberOperations;
import interfaces.NotificationService;
import interfaces.Reservable;
import items.LibraryItem;
import model.Loan;
import model.Member;

import java.time.LocalDate;
import java.util.List;

/** Coordinates checkout, returns and loan history through injected abstractions. */
public class LoanService implements LendingOperations {
    private final LoanRepository loans;
    private final MemberOperations members;
    private final CatalogueOperations catalogue;
    private final FinePolicies fines;
    private final NotificationService notifier;

    public LoanService(
            LoanRepository loans,
            MemberOperations members,
            CatalogueOperations catalogue,
            FinePolicies fines,
            NotificationService notifier) {
        this.loans = loans;
        this.members = members;
        this.catalogue = catalogue;
        this.fines = fines;
        this.notifier = notifier;
    }

    @Override
    public String borrowItem(String memberId, String isbn, LocalDate date, boolean gracePeriod) {
        Member member = members.findMember(memberId);
        LibraryItem item = catalogue.findItem(isbn);
        if (date == null || !(item instanceof Borrowable)) {
            throw new IllegalArgumentException("Checkout requires a date and a printed book.");
        }
        if (loans.findActiveByIsbn(isbn) != null) {
            throw new IllegalStateException("Book already on loan.");
        }
        Borrowable book = (Borrowable) item;
        Reservable hold = item instanceof Reservable ? (Reservable) item : null;
        if (hold != null && hold.isReserved() && !hold.getReservedBy().equals(memberId)) {
            throw new IllegalStateException("Reserved for another member.");
        }
        if (!member.canBorrow()) {
            throw new UnsupportedOperationException("Guests have reading-room access only.");
        }

        boolean faculty = member.getType().equals("FACULTY");
        int limit = faculty ? 10 : 3;
        if (activeCount(memberId) >= limit) {
            throw new IllegalStateException("Borrowing limit reached (" + limit + ").");
        }

        String id = loans.nextId();
        LocalDate dueDate = date.plusDays(faculty ? 30 : 14);
        Loan loan = new Loan(id, member, book, date, dueDate, gracePeriod);
        loans.save(loan);
        if (hold != null) {
            hold.setReservedBy(null);
        }
        System.out.println(member.getName() + " borrowed " + book.getTitle() + ".");
        notifier.send(member, id + " | " + book.getTitle() + " due on " + loan.getDueDate());
        return id;
    }

    @Override
    public long returnItem(String memberId, String loanId, LocalDate date) {
        Loan loan = loans.findById(loanId);
        if (loan == null || !loan.getMember().getId().equals(memberId)) {
            throw new IllegalArgumentException("No matching loan.");
        }
        if (loan.isReturned()) {
            throw new IllegalStateException("Loan already returned.");
        }
        long late = loan.daysLateOn(date);
        long fine = fines.forLoan(loan).calculate(late);
        loan.markReturned(date, fine);
        loans.save(loan);
        notifier.send(loan.getMember(), loan.getId() + " | " + loan.getBook().getTitle()
                + " returned, " + late + " days late. Fine: LKR " + fine);
        if (loan.getBook() instanceof Reservable) {
            Reservable hold = (Reservable) loan.getBook();
            if (hold.isReserved()) {
                notifier.send(members.findMember(hold.getReservedBy()),
                        loan.getBook().getTitle() + " is ready for collection.");
            }
        }
        return fine;
    }

    @Override
    public List<Loan> getLoanHistory(String memberId) {
        Member member = members.findMember(memberId);
        return loans.findByMember(member.getId());
    }

    @Override
    public int activeCount(String memberId) {
        int count = 0;
        for (Loan loan : getLoanHistory(memberId)) {
            if (!loan.isReturned()) {
                count++;
            }
        }
        return count;
    }
}
