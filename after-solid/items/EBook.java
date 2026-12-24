package items;

import interfaces.Downloadable;

/** A digital title available for download. */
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
