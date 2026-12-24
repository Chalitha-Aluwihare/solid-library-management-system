package service;

import interfaces.Borrowable;
import interfaces.CatalogueOperations;
import interfaces.FineCalculator;
import interfaces.LendingOperations;
import interfaces.MemberOperations;
import interfaces.NotificationSender;
import items.LibraryItem;
import items.PrintedBook;
import model.Loan;
import model.Member;
import repo.LibraryDatabase;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * ISP — Implements {@link LendingOperations} only.
 *
 * <p>Collaborates through segregated interfaces ({@link MemberOperations}, {@link CatalogueOperations},
 * {@link FineCalculator}, {@link NotificationSender}) rather than a single monolithic contract.
 */
public class LendingService implements LendingOperations {
    private final LibraryDatabase db;
    private final MemberOperations members;
    private final CatalogueOperations catalogue;
    private final FineCalculator fineCalculator;
    private final NotificationSender notifier;

    public LendingService(
            LibraryDatabase db,
            MemberOperations members,
            CatalogueOperations catalogue,
            FineCalculator fineCalculator,
            NotificationSender notifier) {
        this.db = db;
        this.members = members;
        this.catalogue = catalogue;
        this.fineCalculator = fineCalculator;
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
        PrintedBook book = (PrintedBook) item;
        if (book.isReserved() && !book.getReservedBy().equals(memberId)) {
            throw new IllegalStateException("Reserved for another member.");
        }
        if (!member.canBorrow()) {
            throw new UnsupportedOperationException("Guests have reading-room access only.");
        }

        int limit = member.getType().equals("FACULTY") ? 10 : 3;
        if (activeCount(memberId) >= limit) {
            throw new IllegalStateException("Borrowing limit reached (" + limit + ").");
        }

        System.out.println(member.getName() + " borrowed " + book.getTitle() + ".");
        String id = String.format("LN-%03d", db.getLoans().size() + 1);
        Loan loan = new Loan(id, member, book, date, gracePeriod);
        db.getLoans().put(id, loan);
        book.setReservedBy(null);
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
        if (date == null || date.isBefore(loan.getBorrowedOn())) {
            throw new IllegalArgumentException("Invalid return date.");
        }

        long late = Math.max(0, ChronoUnit.DAYS.between(loan.getDueDate(), date));
        long fine = fineCalculator.calculateFine(loan.getMember().getType(), late, loan.hasGracePeriod());
        loan.markReturned(date, fine);
        notifier.sendNotification(loan.getMember(), loan.getId() + " | " + loan.getBook().getTitle()
                + " returned, " + late + " days late. Fine: LKR " + fine);
        if (loan.getBook().isReserved()) {
            notifier.sendNotification(
                    members.findMember(loan.getBook().getReservedBy()),
                    loan.getBook().getTitle() + " is ready for collection.");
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
