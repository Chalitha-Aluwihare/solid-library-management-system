package items;

import interfaces.Downloadable;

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
