package model;

import interfaces.Borrowable;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Tracks checkout, due and return dates and the assessed fine. */
public class Loan {
    private final String id;
    private final BorrowingMember member;
    private final Borrowable book;
    private final LocalDate borrowedOn;
    private final LocalDate dueDate;
    private final boolean gracePeriod;
    private LocalDate returnedOn;
    private long fine;

    public Loan(String id, BorrowingMember member, Borrowable book,
                LocalDate borrowedOn, boolean gracePeriod) {
        if (member == null || book == null || borrowedOn == null) {
            throw new IllegalArgumentException("A borrower, book and checkout date are required.");
        }
        int periodDays = member.getLoanPeriodDays();
        if (periodDays <= 0) {
            throw new IllegalArgumentException("The loan period must be positive.");
        }
        this.id = id;
        this.member = member;
        this.book = book;
        this.borrowedOn = borrowedOn;
        this.dueDate = borrowedOn.plusDays(periodDays);
        this.gracePeriod = gracePeriod;
    }

    public String getId() {
        return id;
    }

    public BorrowingMember getMember() {
        return member;
    }

    public Borrowable getBook() {
        return book;
    }

    public LocalDate getBorrowedOn() {
        return borrowedOn;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public boolean hasGracePeriod() {
        return gracePeriod;
    }

    public LocalDate getReturnedOn() {
        return returnedOn;
    }

    public long getFine() {
        return fine;
    }

    public boolean isReturned() {
        return returnedOn != null;
    }

    public boolean wasActiveOn(LocalDate date) {
        return !borrowedOn.isAfter(date) && (returnedOn == null || returnedOn.isAfter(date));
    }

    private void validateReturnDate(LocalDate date) {
        if (date == null || date.isBefore(borrowedOn)) {
            throw new IllegalArgumentException("Invalid return date.");
        }
    }

    public long daysLateOn(LocalDate date) {
        validateReturnDate(date);
        return Math.max(0, ChronoUnit.DAYS.between(dueDate, date));
    }

    public void markReturned(LocalDate returnedOn, long fine) {
        if (isReturned()) {
            throw new IllegalStateException("Loan already returned.");
        }
        validateReturnDate(returnedOn);
        if (fine < 0) {
            throw new IllegalArgumentException("Fine cannot be negative.");
        }
        this.returnedOn = returnedOn;
        this.fine = fine;
    }
}
