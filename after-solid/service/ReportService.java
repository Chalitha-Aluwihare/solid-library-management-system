package service;

import interfaces.ReportGenerator;
import model.Loan;
import repo.LibraryDatabase;

import java.time.LocalDate;
import java.time.YearMonth;

/**
 * ISP — Implements {@link ReportGenerator} only.
 *
 * <p>Admin/reporting clients never depend on lending, catalogue writes, downloads, or messaging.
 */
public class ReportService implements ReportGenerator {
    private final LibraryDatabase db;

    public ReportService(LibraryDatabase db) {
        this.db = db;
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
            if (!loan.getBorrowedOn().isAfter(end)
                    && (loan.getReturnedOn() == null || loan.getReturnedOn().isAfter(end))) {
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
