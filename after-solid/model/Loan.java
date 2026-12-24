package model;
import items.PrintedBook;
import java.time.LocalDate;

public class Loan {
    private final String id;
    private final BorrowingMember member; 
    private final PrintedBook book;
    private final LocalDate borrowedOn;
    private final LocalDate dueDate;
    private final boolean gracePeriod;
    private LocalDate returnedOn;
    private long fine;

    public Loan(String id, BorrowingMember member, PrintedBook book, LocalDate borrowedOn, boolean gracePeriod) {
        this.id = id;
        this.member = member;
        this.book = book;
        this.borrowedOn = borrowedOn;
        this.dueDate = borrowedOn.plusDays(member.getLoanPeriodDays());
        this.gracePeriod = gracePeriod;
    }

    public String getId() {
        return id;
    }

    public BorrowingMember getMember() {
        return member;
    }

    public PrintedBook getBook() {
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

    public void markReturned(LocalDate returnedOn, long fine) {
        this.returnedOn = returnedOn;
        this.fine = fine;
    }
}
