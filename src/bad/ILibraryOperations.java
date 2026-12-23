package bad;

/**
 * Monolithic "fat" interface bundling unrelated library responsibilities.
 *
 * <p><strong>ISP Violation:</strong> Any implementing class is forced to implement book catalog,
 * member management, loan processing, fine calculation, notification delivery, persistence, and
 * reporting methods even when it only needs a subset of them.
 */
public interface ILibraryOperations {
    void addBook(String isbn, String title, String author);

    void removeBook(String isbn);

    void registerMember(BadMember member);

    void borrowBook(String memberId, String isbn);

    double returnBook(String memberId, String isbn, int daysLate);

    double calculateFine(String memberType, int daysLate);

    void sendEmailNotification(String recipient, String message);

    void sendSMSNotification(String recipient, String message);

    void saveToMySQLDatabase(String record);

    void generateMonthlyReport();
}
