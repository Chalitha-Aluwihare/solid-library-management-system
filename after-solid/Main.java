import interfaces.CatalogueOperations;
import interfaces.DownloadOperations;
import interfaces.LendingOperations;
import interfaces.LoanRepository;
import interfaces.MemberOperations;
import interfaces.NotificationSender;
import interfaces.ReadingOperations;
import interfaces.ReportGenerator;
import interfaces.ReservationOperations;
import items.EBook;
import items.PrintedBook;
import model.FacultyMember;
import model.GuestMember;
import model.Loan;
import model.Member;
import model.StudentMember;
import notification.EmailNotificationService;
import notification.NotificationDispatcher;
import notification.PushNotificationService;
import notification.SMSNotificationService;
import repo.LibraryDatabase;
import repository.InMemoryLoanRepository;
import service.BookService;
import service.DownloadService;
import service.FinePolicies;
import service.LoanService;
import service.MemberService;
import service.ReadingRoomService;
import service.ReportService;
import service.ReservationService;
import strategy.FacultyFineStrategy;
import strategy.GracePeriodFineStrategy;
import strategy.StudentFineStrategy;

import java.time.LocalDate;
import java.time.YearMonth;

/** Demonstrates library registration, checkout, returns and reporting. */
public class Main {
    public static void main(String[] args) {
        LibraryDatabase db = new LibraryDatabase();

        CatalogueOperations catalogue = new BookService(db);
        MemberOperations members = new MemberService(db);

        FinePolicies fines = new FinePolicies();
        fines.register("STUDENT", new StudentFineStrategy());
        fines.register("FACULTY", new FacultyFineStrategy());
        fines.registerGracePeriod("STUDENT", new GracePeriodFineStrategy(3, 50));

        // Storage and delivery are chosen here; LoanService sees only the interfaces.
        LoanRepository loans = new InMemoryLoanRepository(db);
        NotificationDispatcher dispatcher = new NotificationDispatcher(db);
        dispatcher.register("EMAIL", new EmailNotificationService());
        dispatcher.register("SMS", new SMSNotificationService());
        dispatcher.register("PUSH", new PushNotificationService());
        // Reservations and the welcome message use the NotificationSender interface.
        NotificationSender notifier = dispatcher::send;

        ReadingOperations readingRoom = new ReadingRoomService(db, members, catalogue);
        ReservationOperations reservations = new ReservationService(db, members, catalogue, notifier);
        DownloadOperations downloads = new DownloadService(members, catalogue);
        LendingOperations lending = new LoanService(loans, members, catalogue, fines, dispatcher);
        ReportGenerator reports = new ReportService(db);

        seedCatalogue(catalogue);
        GuestMember guest = seedMembers(members);

        System.out.println("Library catalogue");
        reports.printCatalogue();
        sendWelcome(notifier, guest, "Reading-room pass " + guest.getPassId() + " is ready.");
        readingRoom.readItem("G001", "ISBN-105");
        downloads.downloadItem("S001", "ISBN-106");

        System.out.println("\nBook issues");
        runLendingAndReservations(lending, reservations);

        System.out.println("\nMonthly reports");
        runReports(reports);
    }

    private static void seedCatalogue(CatalogueOperations catalogue) {
        catalogue.addItem(new PrintedBook("ISBN-101", "Madol Doova", "Martin Wickramasinghe"));
        catalogue.addItem(new PrintedBook("ISBN-102", "Gamperaliya", "Martin Wickramasinghe"));
        catalogue.addItem(new PrintedBook("ISBN-103", "Amba Yaluwo", "T. B. Ilangaratne"));
        catalogue.addItem(new PrintedBook("ISBN-104", "Golu Hadawatha", "Karunasena Jayalath"));
        catalogue.addItem(new PrintedBook("ISBN-105", "Senkottan", "Mahinda Prasad Masimbula"));
        catalogue.addItem(new EBook("ISBN-106", "Library Guide", "Library Staff"));
    }

    private static GuestMember seedMembers(MemberOperations members) {
        members.registerMember(new StudentMember(
                "S001", "Amaya Perera", "amaya@example.com", "077-0000001", "SMS"));
        members.registerMember(new FacultyMember(
                "F001", "Dr. Kasun Silva", "kasun@example.com", "077-0000002", "PUSH"));
        GuestMember guest = new GuestMember(
                "G001", "Nimal Fernando", "nimal@example.com", "077-0000003", "PASS-09");
        members.registerMember(guest);
        return guest;
    }

    private static void sendWelcome(NotificationSender notifier, Member member, String message) {
        notifier.sendNotification(member, message);
    }

    private static void runLendingAndReservations(
            LendingOperations lending,
            ReservationOperations reservations) {
        LocalDate start = LocalDate.of(2026, 12, 1);
        String first = lending.borrowItem("S001", "ISBN-101", start, false);
        // Only the second loan has a three-day grace period.
        String second = lending.borrowItem("S001", "ISBN-102", start, true);
        lending.borrowItem("S001", "ISBN-103", start, false);
        try {
            lending.borrowItem("S001", "ISBN-104", start, false);
        } catch (IllegalStateException e) {
            System.out.println("Fourth student loan declined: " + e.getMessage());
        }

        String facultyLoan = lending.borrowItem("F001", "ISBN-104", start, false);
        reservations.reserveItem("F001", "ISBN-101");
        try {
            lending.borrowItem("G001", "ISBN-105", start, false);
        } catch (IllegalStateException e) {
            System.out.println("Guest checkout declined: " + e.getMessage());
        }

        System.out.println("\nReturns");
        LocalDate studentReturn = LocalDate.of(2026, 12, 20);
        lending.returnItem("S001", first, studentReturn);
        lending.returnItem("S001", second, studentReturn);
        lending.returnItem("F001", facultyLoan, LocalDate.of(2027, 1, 5));

        System.out.println("\nStudent loan history");
        for (Loan loan : lending.getLoanHistory("S001")) {
            String status = loan.isReturned() ? "Returned on " + loan.getReturnedOn() : "On loan";
            System.out.println(loan.getId() + " | " + loan.getBook().getTitle() + " | " + status);
        }
    }

    private static void runReports(ReportGenerator reports) {
        reports.generateMonthlyReport(YearMonth.of(2026, 12));
        reports.generateMonthlyReport(YearMonth.of(2027, 1));
        reports.printSummary();
    }
}
