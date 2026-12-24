package items;

import interfaces.Borrowable;
import interfaces.Reservable;

/**
 * Physical book copy that can be borrowed and reserved, but not downloaded.
 *
 * <p><strong>ISP:</strong> Implements {@link Borrowable} and {@link Reservable} only (does not
 * implement {@code Downloadable}).
 */
public class PrintedBook extends LibraryItem implements Borrowable, Reservable {
    private String reservedBy;

    public PrintedBook(String isbn, String title, String author) {
        super(isbn, title, author);
    }

    @Override
    public String getReservedBy() {
        return reservedBy;
    }

    @Override
    public void setReservedBy(String memberId) {
        this.reservedBy = memberId;
    }

    @Override
    public boolean isReserved() {
        return reservedBy != null;
    }

    @Override
    public String getDefaultStatus() {
        return "Available";
    }
}
