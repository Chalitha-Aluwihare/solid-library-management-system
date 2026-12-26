package interfaces;

import java.time.YearMonth;

public interface ReportGenerator {
    void generateMonthlyReport(YearMonth month);

    void printSummary();
}
