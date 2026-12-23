package bad;

/**
 * Entry point demonstrating the non-SOLID baseline ({@link LibrarySystemBad}) and its failures.
 */
public class MainBad {

    public static void main(String[] args) {
        System.out.println("=== NON-SOLID BASELINE DEMO (ICT 431-2) ===");

        LibrarySystemBad system = new LibrarySystemBad();

        // SRP & DIP: book persistence is hardcoded to MySQL inside the God class.
        system.addBook("ISBN-101", "Madol Doova", "Martin Wickramasinghe");
        system.addBook("ISBN-102", "Gamperaliya", "Martin Wickramasinghe");

        BadMember student = new BadMember("M001", "Amaya Perera", "STUDENT");
        BadMember faculty = new BadMember("M002", "Dr. Kasun Silva", "FACULTY");
        BadGuestMember guest = new BadGuestMember("M003", "Nimal Fernando");

        system.registerMember(student);
        system.registerMember(faculty);
        system.registerMember(guest);

        System.out.println("\n--- Normal Student & Faculty Flows ---");
        system.borrowBook("M001", "ISBN-101");
        system.borrowBook("M002", "ISBN-102");

        System.out.println("\n--- Hardcoded OCP Fine Calculation (if/else chain) ---");
        system.returnBook("M001", "ISBN-101", 4);
        system.returnBook("M002", "ISBN-102", 4);

        System.out.println("\n--- LSP Violation: Substituting BadGuestMember as BadMember ---");
        try {
            system.borrowBook("M003", "ISBN-101");
        } catch (UnsupportedOperationException ex) {
            System.out.println("[BAD-ERROR] Runtime crash caught: " + ex.getMessage());
        }

        System.out.println("\n--- ISP & SRP: Unrelated Report Method on Same Fat Interface ---");
        system.generateMonthlyReport();
        System.out.println("=== END OF NON-SOLID DEMO ===");
    }
}
