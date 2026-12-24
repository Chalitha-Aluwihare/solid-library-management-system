package items;

import model.Book;

/** Shares book details across catalogue formats. */
public abstract class LibraryItem {
    private final Book book;

    protected LibraryItem(String isbn, String title, String author) {
        this.book = new Book(isbn, title, author);
    }

    public String getIsbn() {
        return book.getIsbn();
    }

    public String getTitle() {
        return book.getTitle();
    }

    public String getAuthor() {
        return book.getAuthor();
    }

    public abstract String getDefaultStatus();
}
