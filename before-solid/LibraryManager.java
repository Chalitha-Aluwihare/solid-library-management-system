import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// ISP: A catalogue client also has to depend on loan, messaging and reporting methods.
interface LibraryOperations {
    void addBook(LibraryManager.Book book);

    void removeBook(String isbn);

    void registerMember(LibraryManager.Member member);

    void readBook(String memberId, String isbn);

    void reserveBook(String memberId, String isbn);

    void downloadBook(String memberId, String isbn);

    String borrowBook(String memberId, String isbn, LocalDate date, boolean gracePeriod);

    long returnBook(String memberId, String loanId, LocalDate date);

    long calculateFine(String type, long daysLate, boolean gracePeriod);

    void sendNotification(LibraryManager.Member member, String message);

    void generateMonthlyReport(YearMonth month);
}

// SRP: Catalogue, membership, lending, fines, notifications and reports all
// live here.
public class LibraryManager implements LibraryOperations {
    static class Book {
        final String isbn;
        final String title;
        final String author;
        final boolean digital;
        String reservedBy;

        Book(String isbn, String title, String author, boolean digital) {
            this.isbn = required(isbn);
            this.title = required(title);
            this.author = required(author);
            this.digital = digital;
        }
    }

    static class Member {
        final String id;
        final String name;
        final String type;
        final String email;
        final String phone;
        final String channel;

        Member(String id, String name, String type, String email, String phone, String channel) {
            this.id = required(id);
            this.name = required(name);
            this.type = required(type);
            this.email = required(email);
            this.phone = required(phone);
            this.channel = required(channel);
        }

        void borrowBook(Book book) {
            System.out.println(name + " borrowed " + book.title + ".");
        }
    }

    static class GuestMember extends Member {
        final String passId;

        GuestMember(String id, String name, String email, String phone, String passId) {
            super(id, name, "GUEST", email, phone, "EMAIL");
            this.passId = required(passId);
        }

        // LSP: A valid call on Member fails when the caller receives a guest.
        @Override
        void borrowBook(Book book) {
            throw new UnsupportedOperationException("Guests have reading-room access only.");
        }
    }

    static class Loan {
        final String id;
        final Member member;
        final Book book;
        final LocalDate borrowedOn;
        final LocalDate dueDate;
        final boolean gracePeriod;
        LocalDate returnedOn;
        long fine;

        Loan(String id, Member member, Book book, LocalDate date, boolean gracePeriod) {
            this.id = id;
            this.member = member;
            this.book = book;
            this.borrowedOn = date;
            this.dueDate = date.plusDays(member.type.equals("FACULTY") ? 30 : 14);
            this.gracePeriod = gracePeriod;
        }
    }

    static class Notification {
        final Member recipient;
        final String message;

        Notification(Member recipient, String message) {
            this.recipient = recipient;
            this.message = message;
        }
    }

    // These in-memory tables simulate the database used in the demo.
    static class MySQLDatabase {
        final Map<String, Book> books = new LinkedHashMap<>();
        final Map<String, Member> members = new LinkedHashMap<>();
        final Map<String, Loan> loans = new LinkedHashMap<>();
        final List<Notification> notifications = new ArrayList<>();
    }

    // DIP: The manager chooses a specific database and writes to its tables
    // directly.
    private final MySQLDatabase db = new MySQLDatabase();

    private static String required(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("A required field is empty.");
        }
        return value.trim();
    }

    @Override
    public void addBook(Book book) {
        if (db.books.putIfAbsent(book.isbn, book) != null) {
            throw new IllegalArgumentException("Duplicate ISBN: " + book.isbn);
        }
    }

    public Book findBook(String isbn) {
        Book book = db.books.get(isbn);
        if (book == null) {
            throw new IllegalArgumentException("Unknown ISBN: " + isbn);
        }
        return book;
    }

    @Override
    public void removeBook(String isbn) {
        Book book = findBook(isbn);
        if (activeLoan(book) != null || book.reservedBy != null) {
            throw new IllegalStateException("Cannot remove a borrowed or reserved book.");
        }
        db.books.remove(isbn);
    }

    @Override
    public void registerMember(Member member) {
        if (!member.type.equals("STUDENT") && !member.type.equals("FACULTY")
                && !(member instanceof GuestMember)) {
            throw new IllegalArgumentException("Unknown member type.");
        }
        if (!member.channel.equals("EMAIL") && !member.channel.equals("SMS")
                && !member.channel.equals("PUSH")) {
            throw new IllegalArgumentException("Unknown notification channel.");
        }
        if (db.members.putIfAbsent(member.id, member) != null) {
            throw new IllegalArgumentException("Duplicate member ID: " + member.id);
        }
    }

    public Member findMember(String id) {
        Member member = db.members.get(id);
        if (member == null) {
            throw new IllegalArgumentException("Unknown member: " + id);
        }
        return member;
    }

    public void printCatalogue() {
        for (Book book : db.books.values()) {
            String status = book.digital ? "E-book" : "Available";
            if (activeLoan(book) != null) {
                status = "On loan";
            }
            if (book.reservedBy != null) {
                status += ", reserved";
            }
            System.out.println(book.isbn + " | " + book.title + " by " + book.author + " | " + status);
        }
    }

    @Override
    public void readBook(String memberId, String isbn) {
        Member member = findMember(memberId);
        Book book = findBook(isbn);
        if (activeLoan(book) != null) {
            throw new IllegalStateException("This copy is on loan.");
        }
        String pass = member instanceof GuestMember ? " (" + ((GuestMember) member).passId + ")" : "";
        System.out.println(member.name + pass + " reads " + book.title + " in the reading room.");
    }

    @Override
    public void downloadBook(String memberId, String isbn) {
        Member member = findMember(memberId);
        Book book = findBook(isbn);
        if (!book.digital || member.type.equals("GUEST")) {
            throw new IllegalStateException("Downloads require an e-book and a borrowing member.");
        }
        System.out.println("Download preview: " + member.name + " - " + book.title);
    }

    @Override
    public void reserveBook(String memberId, String isbn) {
        Member member = findMember(memberId);
        Book book = findBook(isbn);
        Loan current = activeLoan(book);
        if (member.type.equals("GUEST") || book.digital || current == null || current.member == member) {
            throw new IllegalStateException("Only another borrower's printed copy can be reserved.");
        }
        if (book.reservedBy != null) {
            throw new IllegalStateException("This copy is already reserved.");
        }
        book.reservedBy = member.id;
        sendNotification(member, "Reserved " + book.title + ".");
    }

    private Loan activeLoan(Book book) {
        for (Loan loan : db.loans.values()) {
            if (loan.book == book && loan.returnedOn == null) {
                return loan;
            }
        }
        return null;
    }

    public List<Loan> getLoanHistory(String memberId) {
        Member member = findMember(memberId);
        List<Loan> history = new ArrayList<>();
        for (Loan loan : db.loans.values()) {
            if (loan.member == member) {
                history.add(loan);
            }
        }
        return history;
    }

    public int activeCount(String memberId) {
        int count = 0;
        for (Loan loan : getLoanHistory(memberId)) {
            if (loan.returnedOn == null) {
                count++;
            }
        }
        return count;
    }

    @Override
    public String borrowBook(String memberId, String isbn, LocalDate date, boolean gracePeriod) {
        Member member = findMember(memberId);
        Book book = findBook(isbn);
        if (date == null || book.digital) {
            throw new IllegalArgumentException("Checkout requires a date and a printed book.");
        }
        if (activeLoan(book) != null) {
            throw new IllegalStateException("Book already on loan.");
        }
        if (book.reservedBy != null && !book.reservedBy.equals(memberId)) {
            throw new IllegalStateException("Reserved for another member.");
        }

        int limit = member.type.equals("FACULTY") ? 10 : 3;
        if (activeCount(memberId) >= limit) {
            throw new IllegalStateException("Borrowing limit reached (" + limit + ").");
        }

        // The inherited method can fail here, even for an available copy.
        member.borrowBook(book);
        String id = String.format("LN-%03d", db.loans.size() + 1);
        Loan loan = new Loan(id, member, book, date, gracePeriod);
        db.loans.put(id, loan);
        book.reservedBy = null;
        sendNotification(member, id + " | " + book.title + " due on " + loan.dueDate);
        return id;
    }

    @Override
    public long returnBook(String memberId, String loanId, LocalDate date) {
        Loan loan = db.loans.get(loanId);
        if (loan == null || !loan.member.id.equals(memberId)) {
            throw new IllegalArgumentException("No matching loan.");
        }
        if (loan.returnedOn != null) {
            throw new IllegalStateException("Loan already returned.");
        }
        if (date == null || date.isBefore(loan.borrowedOn)) {
            throw new IllegalArgumentException("Invalid return date.");
        }

        long late = Math.max(0, ChronoUnit.DAYS.between(loan.dueDate, date));
        loan.fine = calculateFine(loan.member.type, late, loan.gracePeriod);
        loan.returnedOn = date;
        sendNotification(loan.member, loan.id + " | " + loan.book.title + " returned, "
                + late + " days late. Fine: LKR " + loan.fine);
        if (loan.book.reservedBy != null) {
            sendNotification(findMember(loan.book.reservedBy), loan.book.title + " is ready for collection.");
        }
        return loan.fine;
    }

    @Override
    public long calculateFine(String type, long daysLate, boolean gracePeriod) {
        // OCP: Each new rate or grace rule requires another change here.
        if (daysLate <= 0) {
            return 0;
        }
        if (type.equals("FACULTY")) {
            return daysLate * 20;
        }
        if (type.equals("STUDENT")) {
            long chargeableDays = gracePeriod ? Math.max(0, daysLate - 3) : daysLate;
            return chargeableDays * 50;
        }
        throw new IllegalArgumentException("Unknown borrower type.");
    }

    @Override
    public void sendNotification(Member member, String message) {
        // DIP: Delivery details are hardcoded in the same class as checkout.
        db.notifications.add(new Notification(member, message));
        if (member.channel.equals("EMAIL")) {
            System.out.println("[Email] " + member.email + " | " + message);
        } else if (member.channel.equals("SMS")) {
            System.out.println("[SMS] " + member.phone + " | " + message);
        } else {
            System.out.println("[Push] " + member.id + " | " + message);
        }
    }

    @Override
    public void generateMonthlyReport(YearMonth month) {
        int issued = 0;
        int returned = 0;
        int outstanding = 0;
        long fines = 0;
        LocalDate end = month.atEndOfMonth();
        for (Loan loan : db.loans.values()) {
            if (YearMonth.from(loan.borrowedOn).equals(month)) {
                issued++;
            }
            if (loan.returnedOn != null && YearMonth.from(loan.returnedOn).equals(month)) {
                returned++;
                fines += loan.fine;
            }
            if (!loan.borrowedOn.isAfter(end) && (loan.returnedOn == null || loan.returnedOn.isAfter(end))) {
                outstanding++;
            }
        }
        System.out.println(month + " | Issued: " + issued + " | Returned: " + returned
                + " | Active at month end: " + outstanding + " | Fines: LKR " + fines);
    }

    public void printSummary() {
        int active = 0;
        for (Loan loan : db.loans.values()) {
            if (loan.returnedOn == null) {
                active++;
            }
        }
        System.out.println("Books: " + db.books.size() + " | Members: " + db.members.size()
                + " | Active loans: " + active + " | Notifications: " + db.notifications.size());
    }
}
