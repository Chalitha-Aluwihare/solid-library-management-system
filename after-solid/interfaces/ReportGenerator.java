package interfaces;

import java.time.YearMonth;

/** Produces catalogue, monthly and current status reports. */
public interface ReportGenerator {
    void printCatalogue();

    void generateMonthlyReport(YearMonth month);

    void printSummary();
}
