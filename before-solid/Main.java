import java.time.LocalDate;
import java.time.YearMonth;

public class Main {
    public static void main(String[] args) {
        LibraryManager library = new LibraryManager();
        library.addBook(new LibraryManager.Book("ISBN-101", "Madol Doova", "Martin Wickramasinghe", false));
        library.addBook(new LibraryManager.Book("ISBN-102", "Gamperaliya", "Martin Wickramasinghe", false));
        library.addBook(new LibraryManager.Book("ISBN-103", "Amba Yaluwo", "T. B. Ilangaratne", false));
        library.addBook(new LibraryManager.Book("ISBN-104", "Golu Hadawatha", "Karunasena Jayalath", false));
        library.addBook(new LibraryManager.Book("ISBN-105", "Senkottan", "Mahinda Prasad Masimbula", false));
        library.addBook(new LibraryManager.Book("ISBN-106", "Library Guide", "Library Staff", true));

        library.registerMember(new LibraryManager.Member(
                "S001", "Amaya Perera", "STUDENT", "amaya@example.com", "077-0000001", "SMS"));
        library.registerMember(new LibraryManager.Member(
                "F001", "Dr. Kasun Silva", "FACULTY", "kasun@example.com", "077-0000002", "PUSH"));
        LibraryManager.GuestMember guest = new LibraryManager.GuestMember(
                "G001", "Nimal Fernando", "nimal@example.com", "077-0000003", "PASS-09");
        library.registerMember(guest);

        System.out.println("Library catalogue");
        library.printCatalogue();
        library.sendNotification(guest, "Reading-room pass " + guest.passId + " is ready.");
        library.readBook("G001", "ISBN-105");
        library.downloadBook("S001", "ISBN-106");

        System.out.println("\nBook issues");
        LocalDate start = LocalDate.of(2026, 12, 1);
        String first = library.borrowBook("S001", "ISBN-101", start, false);
        // Only the second loan has a three-day grace period.
        String second = library.borrowBook("S001", "ISBN-102", start, true);
        library.borrowBook("S001", "ISBN-103", start, false);
        try {
            library.borrowBook("S001", "ISBN-104", start, false);
        } catch (IllegalStateException e) {
            System.out.println("Fourth student loan declined: " + e.getMessage());
        }

        String facultyLoan = library.borrowBook("F001", "ISBN-104", start, false);
        library.reserveBook("F001", "ISBN-101");
        try {
            library.borrowBook("G001", "ISBN-105", start, false);
        } catch (UnsupportedOperationException e) {
            System.out.println("Guest checkout failed: " + e.getMessage());
        }

        System.out.println("\nReturns");
        LocalDate studentReturn = LocalDate.of(2026, 12, 20);
        library.returnBook("S001", first, studentReturn);
        library.returnBook("S001", second, studentReturn);
        library.returnBook("F001", facultyLoan, LocalDate.of(2027, 1, 5));

        System.out.println("\nStudent loan history");
        for (LibraryManager.Loan loan : library.getLoanHistory("S001")) {
            String status = loan.returnedOn == null ? "On loan" : "Returned on " + loan.returnedOn;
            System.out.println(loan.id + " | " + loan.book.title + " | " + status);
        }

        System.out.println("\nMonthly reports");
        library.generateMonthlyReport(YearMonth.of(2026, 12));
        library.generateMonthlyReport(YearMonth.of(2027, 1));
        library.printSummary();
    }
}
