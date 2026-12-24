package items;

import interfaces.Downloadable;

/**
 * Digital library item that can be downloaded, but not borrowed or reserved as a physical copy.
 *
 * <p><strong>ISP:</strong> Implements {@link Downloadable} only (does not implement
 * {@code Borrowable} or {@code Reservable}).
 */
public class EBook extends LibraryItem implements Downloadable {

    public EBook(String isbn, String title, String author) {
        super(isbn, title, author);
    }

    @Override
    public String getDownloadLabel() {
        return getTitle() + " (" + getIsbn() + ")";
    }

    @Override
    public String getDefaultStatus() {
        return "E-book";
    }
}
