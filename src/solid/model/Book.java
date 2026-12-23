package solid.model;

/**
 * Domain model representing a single book in the library catalog.
 *
 * <p><strong>SRP:</strong> Holds book metadata and availability state only. Persistence, search,
 * and loan policy decisions belong in repositories and services.
 */
public class Book {

    private final String isbn;
    private final String title;
    private final String author;
    private boolean available;

    public Book(String isbn, String title, String author) {
        if (isbn == null || isbn.trim().isEmpty()) {
            throw new IllegalArgumentException("ISBN must not be blank.");
        }
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title must not be blank.");
        }
        if (author == null || author.trim().isEmpty()) {
            throw new IllegalArgumentException("Author must not be blank.");
        }
        this.isbn = isbn.trim();
        this.title = title.trim();
        this.author = author.trim();
        this.available = true;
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

    public boolean isAvailable() {
        return available;
    }

    public void markAsBorrowed() {
        if (!available) {
            throw new IllegalStateException("Book is already borrowed: " + isbn);
        }
        this.available = false;
    }

    public void markAsReturned() {
        this.available = true;
    }

    @Override
    public String toString() {
        return String.format("%s (%s) by %s [%s]",
                title, isbn, author, available ? "Available" : "Borrowed");
    }
}
