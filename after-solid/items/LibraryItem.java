package items;

/**
 * Shared base class for all catalogue items (printed books and e-books).
 *
 * <p>Holds only common metadata. Capabilities such as borrowing, reserving, and downloading are
 * separated into narrow interfaces ({@code Borrowable}, {@code Reservable}, {@code Downloadable}).
 */
public abstract class LibraryItem {
    private final String isbn;
    private final String title;
    private final String author;

    protected LibraryItem(String isbn, String title, String author) {
        this.isbn = requireText(isbn, "ISBN");
        this.title = requireText(title, "Title");
        this.author = requireText(author, "Author");
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public abstract String getDefaultStatus();

    protected static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        return value.trim();
    }
}
