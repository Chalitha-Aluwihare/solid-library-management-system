package repo;

import items.LibraryItem;
import model.Loan;
import model.Member;
import model.Notification;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Simulated in-memory database backing the segregated services in this ISP step.
 */
public class LibraryDatabase {
    private final Map<String, LibraryItem> items = new LinkedHashMap<>();
    private final Map<String, Member> members = new LinkedHashMap<>();
    private final Map<String, Loan> loans = new LinkedHashMap<>();
    private final List<Notification> notifications = new ArrayList<>();

    public Map<String, LibraryItem> getItems() {
        return items;
    }

    public Map<String, Member> getMembers() {
        return members;
    }

    public Map<String, Loan> getLoans() {
        return loans;
    }

    public List<Notification> getNotifications() {
        return notifications;
    }

    public Loan findActiveLoan(LibraryItem item) {
        for (Loan loan : loans.values()) {
            if (loan.getBook() == item && !loan.isReturned()) {
                return loan;
            }
        }
        return null;
    }
}
