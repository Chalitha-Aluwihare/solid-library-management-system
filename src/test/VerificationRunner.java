package test;

import solid.interfaces.IFineCalculator;
import solid.interfaces.ILoanRepository;
import solid.interfaces.INotificationSender;
import solid.model.Book;
import solid.model.BorrowingMember;
import solid.model.FacultyMember;
import solid.model.GuestMember;
import solid.model.Loan;
import solid.model.Member;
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
import java.util.ArrayList;
import java.util.List;

/**
 * Zero-dependency console verification runner for the SOLID Library Management System.
 *
 * <p>Covers:
 * <ul>
 *   <li>Student (limit 3) and Faculty (limit 10) borrowing quotas and return slot release</li>
 *   <li>GuestMember LSP safety (no {@link UnsupportedOperationException})</li>
 *   <li>Swapping {@link IFineCalculator} and {@link INotificationSender} strategies without editing
 *       {@link LoanService}</li>
 *   <li>Constructor dependency injection across {@link BookService}, {@link MemberService}, and
 *       {@link LoanService}</li>
 *   <li>Boundary/error conditions (duplicates, unregistered entities, double returns)</li>
 * </ul>
 */
public class VerificationRunner {

    private static int passed = 0;

    public static void main(String[] args) {
        System.out.println("=== SOLID VERIFICATION SUITE ===");

        testStudentBorrowingLimitAndReturn();
        testFacultyBorrowingLimit();
        testGuestMemberLspSafety();
        testFineCalculatorStrategiesAndSwapping();
        testNotificationSenderStrategiesAndSwapping();
        testConstructorInjectionAndEdgeCases();

        System.out.println("\nALL CHECKS PASSED: " + passed + "/" + passed);
    }

    private static void testStudentBorrowingLimitAndReturn() {
        TestContext ctx = createContext(new StandardFineCalculator(), new RecordingNotifier());
        StudentMember student = new StudentMember("S100", "Test Student", "s@uwu.ac.lk", "077-0000001");
        ctx.memberService.registerMember(student);

        List<Book> books = seedBooks(ctx.bookService, "SB-", 4);
        LocalDate start = LocalDate.of(2026, 12, 1);

        Loan loan1 = ctx.loanService.borrowBook(student, books.get(0), start);
        ctx.loanService.borrowBook(student, books.get(1), start);
        ctx.loanService.borrowBook(student, books.get(2), start);

        assertEquals(3, student.getActiveLoanCount(), "Student active loans should be 3");
        assertTrue(!student.canBorrow(), "Student should not be allowed a 4th concurrent loan");
        assertThrows(IllegalStateException.class,
                () -> ctx.loanService.borrowBook(student, books.get(3), start),
                "4th student borrow must throw IllegalStateException");

        // Returning one book frees a slot.
        ctx.loanService.returnBook(loan1.getLoanId(), start.plusDays(10));
        assertEquals(2, student.getActiveLoanCount(), "Student active loans should drop to 2");
        assertTrue(books.get(0).isAvailable(), "Returned book should be available again");

        ctx.loanService.borrowBook(student, books.get(3), start.plusDays(10));
        assertEquals(3, student.getActiveLoanCount(), "Student should be able to borrow again after return");

        pass("StudentMember borrowing limit (3) and return slot release");
    }

    private static void testFacultyBorrowingLimit() {
        TestContext ctx = createContext(new FacultyFineCalculator(), new RecordingNotifier());
        FacultyMember faculty = new FacultyMember("F100", "Test Faculty", "f@uwu.ac.lk", "071-0000002");
        ctx.memberService.registerMember(faculty);

        List<Book> books = seedBooks(ctx.bookService, "FB-", 11);
        LocalDate start = LocalDate.of(2026, 12, 1);

        for (int i = 0; i < 10; i++) {
            Loan loan = ctx.loanService.borrowBook(faculty, books.get(i), start);
            assertEquals(start.plusDays(30), loan.getDueDate(), "Faculty loan duration should be 30 days");
        }

        assertEquals(10, faculty.getActiveLoanCount(), "Faculty active loans should be 10");
        assertThrows(IllegalStateException.class,
                () -> ctx.loanService.borrowBook(faculty, books.get(10), start),
                "11th faculty borrow must throw IllegalStateException");

        pass("FacultyMember borrowing limit (10) and 30-day loan duration");
    }

    private static void testGuestMemberLspSafety() {
        RecordingNotifier notifier = new RecordingNotifier();
        TestContext ctx = createContext(new StandardFineCalculator(), notifier);
        GuestMember guest = new GuestMember("G100", "Test Guest", "g@example.com", "076-0000003", "PASS-01");

        // GuestMember substitutes safely anywhere Member is expected.
        Member asBaseMember = guest;
        ctx.memberService.registerMember(asBaseMember);
        assertEquals("Guest", asBaseMember.getMemberType(), "GuestMember type should be Guest");
        assertTrue(ctx.memberService.findMemberById("G100").isPresent(), "Guest should be persisted");
        assertTrue(guest.canAccessReadingRoom(), "Guest should have reading-room access");
        assertTrue(!(asBaseMember instanceof BorrowingMember),
                "GuestMember must NOT implement/extend BorrowingMember");

        // Notifications work identically for GuestMember without throwing UnsupportedOperationException.
        notifier.sendNotification(asBaseMember, "Welcome to the reading room.");
        assertEquals(1, notifier.messages.size(), "GuestMember notification should be delivered cleanly");

        pass("GuestMember LSP safety (Member substitutable, excluded from BorrowingMember)");
    }

    private static void testFineCalculatorStrategiesAndSwapping() {
        RecordingNotifier notifier = new RecordingNotifier();
        TestContext ctx = createContext(new StandardFineCalculator(), notifier);

        StudentMember student = new StudentMember("S200", "Fine Student", "fs@uwu.ac.lk", "077-1000000");
        ctx.memberService.registerMember(student);
        List<Book> books = seedBooks(ctx.bookService, "FINE-", 3);

        LocalDate borrowDate = LocalDate.of(2026, 12, 1); // Due 2026-12-15
        Loan l1 = ctx.loanService.borrowBook(student, books.get(0), borrowDate);
        Loan l2 = ctx.loanService.borrowBook(student, books.get(1), borrowDate);
        Loan l3 = ctx.loanService.borrowBook(student, books.get(2), borrowDate);

        // 1. StandardFineCalculator: 5 days late * 50 = 250.0
        Loan returned1 = ctx.loanService.returnBook(l1.getLoanId(), LocalDate.of(2026, 12, 20));
        assertDoubleEquals(250.0, returned1.getFineAmount(), "Standard fine for 5 overdue days");

        // 2. FacultyFineCalculator: 5 days late * 20 = 100.0
        ctx.loanService.setFineCalculator(new FacultyFineCalculator());
        Loan returned2 = ctx.loanService.returnBook(l2.getLoanId(), LocalDate.of(2026, 12, 20));
        assertDoubleEquals(100.0, returned2.getFineAmount(), "Faculty fine for 5 overdue days");

        // 3. GracePeriodFineCalculator: 5 days late - 3 free days = 2 * 50 = 100.0
        ctx.loanService.setFineCalculator(new GracePeriodFineCalculator());
        Loan returned3 = ctx.loanService.returnBook(l3.getLoanId(), LocalDate.of(2026, 12, 20));
        assertDoubleEquals(100.0, returned3.getFineAmount(), "Grace period fine for 5 overdue days");

        // Verify boundary values directly on strategies.
        assertDoubleEquals(0.0, new GracePeriodFineCalculator().calculateFine(3L),
                "3 days late should be inside grace period");
        assertDoubleEquals(0.0, new StandardFineCalculator().calculateFine(0L),
                "0 days late should yield 0 fine");
        assertDoubleEquals(0.0, new FacultyFineCalculator().calculateFine(-2L),
                "Negative overdue days should yield 0 fine");

        pass("IFineCalculator strategy swapping without modifying LoanService");
    }

    private static void testNotificationSenderStrategiesAndSwapping() {
        TestContext ctx = createContext(new StandardFineCalculator(), new EmailNotificationSender());
        StudentMember student = new StudentMember("S300", "Notify Student", "ns@uwu.ac.lk", "077-2000000");
        ctx.memberService.registerMember(student);
        List<Book> books = seedBooks(ctx.bookService, "NOT-", 1);

        // Swap across all three concrete strategies.
        ctx.loanService.setNotificationSender(new EmailNotificationSender());
        assertEquals("Email", ctx.loanService.getNotificationSender().getChannelName(), "Email channel");
        Loan loan = ctx.loanService.borrowBook(student, books.get(0), LocalDate.of(2026, 12, 1));

        ctx.loanService.setNotificationSender(new SMSNotificationSender());
        assertEquals("SMS", ctx.loanService.getNotificationSender().getChannelName(), "SMS channel");
        ctx.loanService.getNotificationSender().sendNotification(student, "SMS reminder test");

        ctx.loanService.setNotificationSender(new PushNotificationSender());
        assertEquals("Push", ctx.loanService.getNotificationSender().getChannelName(), "Push channel");
        ctx.loanService.returnBook(loan.getLoanId(), LocalDate.of(2026, 12, 5));

        // Custom injected notifier confirms DIP extensibility.
        RecordingNotifier recorder = new RecordingNotifier();
        ctx.loanService.setNotificationSender(recorder);
        ctx.loanService.borrowBook(student, books.get(0), LocalDate.of(2026, 12, 6));
        assertEquals(1, recorder.messages.size(), "Custom INotificationSender should receive message");

        pass("INotificationSender strategy swapping and custom DIP injection");
    }

    private static void testConstructorInjectionAndEdgeCases() {
        MySQLDatabaseRepository mysqlRepo = new MySQLDatabaseRepository();
        ILoanRepository loanRepo = new InMemoryLoanRepository();
        RecordingNotifier notifier = new RecordingNotifier();

        // Reject null dependencies in constructors.
        assertThrows(NullPointerException.class, () -> new BookService(null), "Null book repo");
        assertThrows(NullPointerException.class, () -> new MemberService(null), "Null member repo");
        assertThrows(NullPointerException.class,
                () -> new LoanService(null, mysqlRepo, loanRepo, new StandardFineCalculator(), notifier),
                "Null book repo in LoanService");

        BookService bookService = new BookService(mysqlRepo);
        MemberService memberService = new MemberService(mysqlRepo);
        LoanService loanService = new LoanService(
                mysqlRepo, mysqlRepo, loanRepo, new StandardFineCalculator(), notifier);

        Book book = new Book("ISBN-EDGE-1", "Viragaya", "Martin Wickramasinghe");
        StudentMember student = new StudentMember("S400", "Edge Student", "es@uwu.ac.lk", "077-3000000");

        // Unregistered entity checks.
        assertThrows(IllegalArgumentException.class,
                () -> loanService.borrowBook(student, book, LocalDate.of(2026, 12, 1)),
                "Unregistered member/book must be rejected");

        bookService.addBook(book);
        memberService.registerMember(student);

        // Duplicate registration checks.
        assertThrows(IllegalArgumentException.class,
                () -> bookService.addBook(new Book("ISBN-EDGE-1", "Duplicate", "Author")),
                "Duplicate ISBN must be rejected");
        assertThrows(IllegalArgumentException.class,
                () -> memberService.registerMember(
                        new StudentMember("S400", "Dup", "dup@uwu.ac.lk", "077-9999999")),
                "Duplicate member ID must be rejected");

        // Borrow and prevent deleting borrowed book or double return.
        Loan loan = loanService.borrowBook(student, book, LocalDate.of(2026, 12, 1));
        assertThrows(IllegalStateException.class,
                () -> bookService.removeBook("ISBN-EDGE-1"),
                "Removing a borrowed book must be rejected");
        assertEquals(1, loanRepo.findActiveLoans().size(), "Active loan count should be 1");

        loanService.returnBook(loan.getLoanId(), LocalDate.of(2026, 12, 10));
        assertThrows(IllegalStateException.class,
                () -> loanService.returnBook(loan.getLoanId(), LocalDate.of(2026, 12, 11)),
                "Double return must be rejected");
        assertEquals(0, loanRepo.findActiveLoans().size(), "Active loan count should be 0");
        assertEquals(1, loanRepo.findByMemberId("S400").size(), "History for S400 should contain 1 loan");

        pass("Constructor DI validation and repository/loan edge cases");
    }

    private static TestContext createContext(IFineCalculator fineCalculator, INotificationSender notifier) {
        MySQLDatabaseRepository mysqlRepo = new MySQLDatabaseRepository();
        ILoanRepository loanRepo = new InMemoryLoanRepository();
        return new TestContext(
                new BookService(mysqlRepo),
                new MemberService(mysqlRepo),
                new LoanService(mysqlRepo, mysqlRepo, loanRepo, fineCalculator, notifier)
        );
    }

    private static List<Book> seedBooks(BookService bookService, String prefix, int count) {
        List<Book> books = new ArrayList<Book>();
        for (int i = 1; i <= count; i++) {
            Book b = new Book(prefix + i, "Book " + i, "Author " + i);
            bookService.addBook(b);
            books.add(b);
        }
        return books;
    }

    private static void pass(String label) {
        passed++;
        System.out.println("[PASS] " + label);
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Assertion failed: " + message);
        }
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (!expected.equals(actual)) {
            throw new AssertionError(message + " | expected=" + expected + ", actual=" + actual);
        }
    }

    private static void assertDoubleEquals(double expected, double actual, String message) {
        if (Math.abs(expected - actual) > 1e-9) {
            throw new AssertionError(message + " | expected=" + expected + ", actual=" + actual);
        }
    }

    private static void assertThrows(Class<? extends Throwable> expectedType, Runnable action, String message) {
        try {
            action.run();
        } catch (Throwable ex) {
            if (expectedType.isInstance(ex)) {
                return;
            }
            throw new AssertionError(message + " | expected=" + expectedType.getSimpleName()
                    + ", actual=" + ex.getClass().getSimpleName());
        }
        throw new AssertionError(message + " | expected=" + expectedType.getSimpleName() + ", nothing thrown");
    }

    private static class TestContext {
        final BookService bookService;
        final MemberService memberService;
        final LoanService loanService;

        TestContext(BookService bookService, MemberService memberService, LoanService loanService) {
            this.bookService = bookService;
            this.memberService = memberService;
            this.loanService = loanService;
        }
    }

    private static class RecordingNotifier implements INotificationSender {
        final List<String> messages = new ArrayList<String>();

        @Override
        public void sendNotification(Member recipient, String message) {
            messages.add(recipient.getMemberId() + ": " + message);
        }

        @Override
        public String getChannelName() {
            return "Recorder";
        }
    }
}
