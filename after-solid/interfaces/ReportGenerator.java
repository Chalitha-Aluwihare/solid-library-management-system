package interfaces;

import java.time.YearMonth;

/**
 * ISP — Segregated reporting contract extracted from {@code LibraryOperations}.
 *
 * <p>Admin/reporting clients only depend on report generation without touching checkout or messaging.
 */
public interface ReportGenerator {
    void printCatalogue();

    void generateMonthlyReport(YearMonth month);

    void printSummary();
}
