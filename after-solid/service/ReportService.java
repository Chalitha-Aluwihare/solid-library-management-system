package service;

import interfaces.ReportGenerator;
import interfaces.Reservable;
import items.LibraryItem;
import model.Loan;
import repo.LibraryDatabase;

import java.time.LocalDate;
import java.time.YearMonth;

/** Member 1 (SRP) - Produces read-only catalogue, monthly and current status reports. */
public class ReportService implements ReportGenerator {
    private final LibraryDatabase db;

    public ReportService(LibraryDatabase db) {
        this.db = db;
    }

    @Override
    public void printCatalogue() {
        for (LibraryItem item : db.getItems().values()) {
            String status = db.findActiveLoan(item) == null ? item.getDefaultStatus() : "On loan";
            if (item instanceof Reservable && ((Reservable) item).isReserved()) {
                status += ", reserved";
            }
            System.out.println(item.getIsbn() + " | " + item.getTitle() + " by "
                    + item.getAuthor() + " | " + status);
        }
    }

    @Override
    public void generateMonthlyReport(YearMonth month) {
        int issued = 0;
        int returned = 0;
        int outstanding = 0;
        long fines = 0;
        LocalDate end = month.atEndOfMonth();
        for (Loan loan : db.getLoans().values()) {
            if (YearMonth.from(loan.getBorrowedOn()).equals(month)) {
                issued++;
            }
            if (loan.getReturnedOn() != null && YearMonth.from(loan.getReturnedOn()).equals(month)) {
                returned++;
                fines += loan.getFine();
            }
            if (loan.wasActiveOn(end)) {
                outstanding++;
            }
        }
        System.out.println(month + " | Issued: " + issued + " | Returned: " + returned
                + " | Active at month end: " + outstanding + " | Fines: LKR " + fines);
    }

    @Override
    public void printSummary() {
        int active = 0;
        for (Loan loan : db.getLoans().values()) {
            if (!loan.isReturned()) {
                active++;
            }
        }
        System.out.println("Items: " + db.getItems().size()
                + " | Members: " + db.getMembers().size()
                + " | Active loans: " + active
                + " | Notifications: " + db.getNotifications().size());
    }
}
