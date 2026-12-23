package solid;

import solid.interfaces.IBookManager;
import solid.interfaces.ILoanRepository;
import solid.interfaces.IMemberManager;
import solid.model.Book;
import solid.model.FacultyMember;
import solid.model.GuestMember;
import solid.model.Loan;
import solid.model.StudentMember;
import solid.repo.InMemoryLoanRepository;
import solid.repo.MySQLDatabaseRepository;
import solid.service.BookService;
import solid.service.LoanService;
import solid.service.MemberService;
import solid.strategy.EmailNotificationSender;
import solid.strategy.FacultyFineCalculator;
import solid.strategy.GracePeriodFineCalculator;
import solid.strategy.PushNotificationSender;
import solid.strategy.SMSNotificationSender;
import solid.strategy.StandardFineCalculator;

import java.time.LocalDate;

/**
 * Composition root demonstrating the refactored SOLID Library Management System.
 *
 * <p>All concrete implementations are wired here via constructor dependency injection so high-level
 * services depend solely on interfaces.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("=== SOLID LIBRARY MANAGEMENT SYSTEM DEMO (ICT 431-2) ===");

        // 1. DIP Composition Root: instantiate concrete repositories and strategies once.
        MySQLDatabaseRepository mysqlRepository = new MySQLDatabaseRepository();
        ILoanRepository loanRepository = new InMemoryLoanRepository();

        // ISP & DIP: each service receives only the repository interface it actually needs.
        IBookManager bookService = new BookService(mysqlRepository);
        IMemberManager memberService = new MemberService(mysqlRepository);
        LoanService loanService = new LoanService(
                mysqlRepository,
                mysqlRepository,
                loanRepository,
                new StandardFineCalculator(),
                new EmailNotificationSender()
        );

        System.out.println("\n--- 1. Registering Books (SRP + ISP + DIP) ---");
        Book madolDoova = new Book("ISBN-101", "Madol Doova", "Martin Wickramasinghe");
        Book gamperaliya = new Book("ISBN-102", "Gamperaliya", "Martin Wickramasinghe");
        Book ambaYaluwo = new Book("ISBN-103", "Amba Yaluwo", "T. B. Ilangaratne");
        Book goluHadawatha = new Book("ISBN-104", "Golu Hadawatha", "Karunasena Jayalath");
        Book senkottan = new Book("ISBN-105", "Senkottan", "Mahinda Prasad Masimbula");

        bookService.addBook(madolDoova);
        bookService.addBook(gamperaliya);
        bookService.addBook(ambaYaluwo);
        bookService.addBook(goluHadawatha);
        bookService.addBook(senkottan);

        System.out.println("\n--- 2. Registering Members (LSP-Safe Hierarchy) ---");
        StudentMember student = new StudentMember(
                "S001", "Amaya Perera", "amaya@uwu.ac.lk", "077-1112233");
        FacultyMember faculty = new FacultyMember(
                "F001", "Dr. Kasun Silva", "kasun@uwu.ac.lk", "071-4445566");
        GuestMember guest = new GuestMember(
                "G001", "Nimal Fernando", "nimal@example.com", "076-7778899", "PASS-2026-09");

        memberService.registerMember(student);
        memberService.registerMember(faculty);
        memberService.registerMember(guest);

        // LSP proof: GuestMember is a valid Member (no UnsupportedOperationException anywhere)
        // and cannot even be passed to loanService.borrowBook(BorrowingMember, ...) at compile time.
        System.out.println("Guest reading-room access verified: " + guest.getName()
                + " | Pass: " + guest.getAccessPassId()
                + " | Can enter reading room: " + guest.canAccessReadingRoom());

        System.out.println("\n--- 3. Borrowing Flow & Student Quota Enforcement (Limit: 3) ---");
        LocalDate borrowDate = LocalDate.of(2026, 12, 1);
        Loan studentLoan1 = loanService.borrowBook(student, madolDoova, borrowDate);
        Loan studentLoan2 = loanService.borrowBook(student, gamperaliya, borrowDate);
        loanService.borrowBook(student, ambaYaluwo, borrowDate);

        try {
            loanService.borrowBook(student, goluHadawatha, borrowDate);
        } catch (IllegalStateException ex) {
            System.out.println("[Quota Check] Expected rejection: " + ex.getMessage());
        }

        System.out.println("\n--- 4. Faculty Borrowing Flow (Limit: 10, Loan Duration: 30 days) ---");
        Loan facultyLoan = loanService.borrowBook(faculty, goluHadawatha, borrowDate);

        System.out.println("\n--- 5. OCP Strategy Swapping (No Edits to LoanService) ---");
        // Return 1: Student 5 days overdue using StandardFineCalculator + EmailNotificationSender.
        // Due: 2026-12-15, Returned: 2026-12-20 (5 days late -> LKR 250.00).
        System.out.println("Active strategy -> " + loanService.getFineCalculator().getPolicyName()
                + " | Channel: " + loanService.getNotificationSender().getChannelName());
        loanService.returnBook(studentLoan1.getLoanId(), LocalDate.of(2026, 12, 20));

        // Return 2: Swap to GracePeriodFineCalculator + SMSNotificationSender at runtime.
        // Due: 2026-12-15, Returned: 2026-12-20 (5 days late - 3 grace days = 2 chargeable -> LKR 100.00).
        loanService.setFineCalculator(new GracePeriodFineCalculator());
        loanService.setNotificationSender(new SMSNotificationSender());
        System.out.println("Swapped strategy -> " + loanService.getFineCalculator().getPolicyName()
                + " | Channel: " + loanService.getNotificationSender().getChannelName());
        loanService.returnBook(studentLoan2.getLoanId(), LocalDate.of(2026, 12, 20));

        // Return 3: Swap to FacultyFineCalculator + PushNotificationSender at runtime.
        // Due: 2026-12-31, Returned: 2027-01-05 (5 days late -> LKR 100.00).
        loanService.setFineCalculator(new FacultyFineCalculator());
        loanService.setNotificationSender(new PushNotificationSender());
        System.out.println("Swapped strategy -> " + loanService.getFineCalculator().getPolicyName()
                + " | Channel: " + loanService.getNotificationSender().getChannelName());
        loanService.returnBook(facultyLoan.getLoanId(), LocalDate.of(2027, 1, 5));

        System.out.println("\n--- 6. Final Repository Summary ---");
        System.out.println("Total books in catalog: " + bookService.getAllBooks().size());
        System.out.println("Total registered members: " + memberService.getAllMembers().size());
        System.out.println("Active loans remaining: " + loanService.getActiveLoans().size());
        for (Loan loan : loanService.getAllLoans()) {
            System.out.println("  " + loan);
        }

        System.out.println("=== END OF SOLID DEMO ===");
    }
}
