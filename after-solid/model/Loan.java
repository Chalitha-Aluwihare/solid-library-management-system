package model;

import interfaces.Borrowable;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Member 1 (SRP) - Tracks the dates, return status and assessed fine of one loan. */
public class Loan {
    private final String id;
    private final Member member;
    private final Borrowable book;
    private final LocalDate borrowedOn;
    private final LocalDate dueDate;
    private final boolean gracePeriod;
    private LocalDate returnedOn;
    private long fine;

    public Loan(String id, Member member, Borrowable book, LocalDate borrowedOn,
                LocalDate dueDate, boolean gracePeriod) {
        if (borrowedOn == null || dueDate == null || dueDate.isBefore(borrowedOn)) {
            throw new IllegalArgumentException("Invalid loan dates.");
        }
        this.id = id;
        this.member = member;
        this.book = book;
        this.borrowedOn = borrowedOn;
        this.dueDate = dueDate;
        this.gracePeriod = gracePeriod;
    }

    public String getId() {
        return id;
    }

    public Member getMember() {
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
