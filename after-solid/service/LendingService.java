package service;

import interfaces.Borrowable;
import interfaces.CatalogueOperations;
import interfaces.LendingOperations;
import interfaces.MemberOperations;
import interfaces.NotificationSender;
import interfaces.Reservable;
import items.LibraryItem;
import model.Loan;
import model.Member;
import repo.LibraryDatabase;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * ISP — Implements {@link LendingOperations} only.
 *
 * <p>Collaborates through segregated interfaces ({@link MemberOperations}, {@link CatalogueOperations},
 * {@link NotificationSender}) and delegates fine selection to {@link FinePolicies}.
 */
public class LendingService implements LendingOperations {
    private final LibraryDatabase db;
    private final MemberOperations members;
    private final CatalogueOperations catalogue;
    private final FinePolicies fines;
    private final NotificationSender notifier;

    public LendingService(
            LibraryDatabase db,
            MemberOperations members,
            CatalogueOperations catalogue,
            FinePolicies fines,
            NotificationSender notifier) {
        this.db = db;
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
        if (db.findActiveLoan(item) != null) {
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

        String id = String.format("LN-%03d", db.getLoans().size() + 1);
        LocalDate dueDate = date.plusDays(faculty ? 30 : 14);
        Loan loan = new Loan(id, member, book, date, dueDate, gracePeriod);
        db.getLoans().put(id, loan);
        if (hold != null) {
            hold.setReservedBy(null);
        }
        System.out.println(member.getName() + " borrowed " + book.getTitle() + ".");
        notifier.sendNotification(member, id + " | " + book.getTitle() + " due on " + loan.getDueDate());
        return id;
    }

    @Override
    public long returnItem(String memberId, String loanId, LocalDate date) {
        Loan loan = db.getLoans().get(loanId);
        if (loan == null || !loan.getMember().getId().equals(memberId)) {
            throw new IllegalArgumentException("No matching loan.");
        }
        if (loan.isReturned()) {
            throw new IllegalStateException("Loan already returned.");
        }
        long late = loan.daysLateOn(date);
        long fine = fines.forLoan(loan).calculate(late);
        loan.markReturned(date, fine);
        notifier.sendNotification(loan.getMember(), loan.getId() + " | " + loan.getBook().getTitle()
                + " returned, " + late + " days late. Fine: LKR " + fine);
        if (loan.getBook() instanceof Reservable) {
            Reservable hold = (Reservable) loan.getBook();
            if (hold.isReserved()) {
                notifier.sendNotification(members.findMember(hold.getReservedBy()),
                        loan.getBook().getTitle() + " is ready for collection.");
            }
        }
        return fine;
    }

    @Override
    public List<Loan> getLoanHistory(String memberId) {
        Member member = members.findMember(memberId);
        List<Loan> history = new ArrayList<>();
        for (Loan loan : db.getLoans().values()) {
            if (loan.getMember() == member) {
                history.add(loan);
            }
        }
        return history;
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
