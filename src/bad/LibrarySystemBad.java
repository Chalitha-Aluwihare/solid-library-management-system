package bad;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Initial non-SOLID "God Class" implementing the entire Library Management System in one place.
 *
 * <p>Deliberately demonstrates all five SOLID violations for ICT 431-2 baseline comparison:
 * <ul>
 *   <li><strong>SRP:</strong> Handles books, members, loans, fines, emails, SMS, MySQL storage,
 *       and monthly reports in a single class.</li>
 *   <li><strong>OCP:</strong> Hardcodes fine rules in an {@code if/else} chain; adding a new fine
 *       policy or notification channel requires editing this class directly.</li>
 *   <li><strong>LSP:</strong> Stores {@link BadMember} references and invokes {@code borrowBook()}
 *       assuming every subtype supports borrowing, crashing for {@link BadGuestMember}.</li>
 *   <li><strong>ISP:</strong> Implements the fat {@link ILibraryOperations} interface including
 *       unused/unsupported stub methods.</li>
 *   <li><strong>DIP:</strong> Directly hardcodes MySQL storage and notification logic instead of
 *       depending on injected abstractions.</li>
 * </ul>
 */
public class LibrarySystemBad implements ILibraryOperations {

    private final Map<String, String> books = new HashMap<String, String>();
    private final Map<String, BadMember> members = new HashMap<String, BadMember>();
    private final List<String> activeLoans = new ArrayList<String>();

    @Override
    public void addBook(String isbn, String title, String author) {
        books.put(isbn, title + " by " + author);
        // DIP violation: tightly coupled to a hardcoded MySQL persistence method.
        saveToMySQLDatabase("BOOK|" + isbn + "|" + title + "|" + author);
    }

    @Override
    public void removeBook(String isbn) {
        books.remove(isbn);
        saveToMySQLDatabase("DELETE_BOOK|" + isbn);
    }

    @Override
    public void registerMember(BadMember member) {
        members.put(member.getMemberId(), member);
        saveToMySQLDatabase("MEMBER|" + member.getMemberId() + "|" + member.getName());
    }

    @Override
    public void borrowBook(String memberId, String isbn) {
        BadMember member = members.get(memberId);
        String bookDetails = books.get(isbn);

        if (member == null || bookDetails == null) {
            System.out.println("[BAD] Borrow failed: member or book not found.");
            return;
        }

        // LSP violation: calling borrowBook() on a BadGuestMember throws UnsupportedOperationException.
        member.borrowBook(bookDetails);
        activeLoans.add(memberId + ":" + isbn);
        sendEmailNotification(member.getName(), "Borrowed '" + bookDetails + "'");
    }

    @Override
    public double returnBook(String memberId, String isbn, int daysLate) {
        BadMember member = members.get(memberId);
        String bookDetails = books.get(isbn);

        if (member == null || bookDetails == null) {
            System.out.println("[BAD] Return failed: member or book not found.");
            return 0.0;
        }

        activeLoans.remove(memberId + ":" + isbn);
        double fine = calculateFine(member.getMemberType(), daysLate);
        System.out.printf("[BAD] %s returned '%s' (%d days late) | Fine: LKR %.2f%n",
                member.getName(), bookDetails, daysLate, fine);
        sendSMSNotification(member.getName(), "Returned '" + bookDetails + "' | Fine: LKR " + fine);
        return fine;
    }

    @Override
    public double calculateFine(String memberType, int daysLate) {
        if (daysLate <= 0) {
            return 0.0;
        }
        // OCP violation: adding a new policy (e.g., GracePeriod) forces modifying this method.
        if ("STUDENT".equalsIgnoreCase(memberType)) {
            return daysLate * 50.0;
        } else if ("FACULTY".equalsIgnoreCase(memberType)) {
            return daysLate * 20.0;
        } else if ("GUEST".equalsIgnoreCase(memberType)) {
            return daysLate * 100.0;
        } else {
            return daysLate * 50.0;
        }
    }

    @Override
    public void sendEmailNotification(String recipient, String message) {
        // SRP & DIP violation: notification logic hardcoded inside the God class.
        System.out.println("[BAD-EMAIL] To: " + recipient + " | " + message);
    }

    @Override
    public void sendSMSNotification(String recipient, String message) {
        System.out.println("[BAD-SMS] To: " + recipient + " | " + message);
    }

    @Override
    public void saveToMySQLDatabase(String record) {
        // DIP violation: concrete persistence detail embedded directly in business logic.
        System.out.println("[BAD-MYSQL] Saving record -> " + record);
    }

    @Override
    public void generateMonthlyReport() {
        // ISP & SRP violation: reporting bundled into the same interface and class.
        System.out.println("[BAD-REPORT] Books: " + books.size()
                + ", Members: " + members.size()
                + ", Active Loans: " + activeLoans.size());
    }
}
