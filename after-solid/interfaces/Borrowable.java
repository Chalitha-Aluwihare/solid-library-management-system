package interfaces;

/**
 * ISP — Item capability interface for physical library copies that can be checked out.
 *
 * <p>Only {@code PrintedBook} implements this interface; {@code EBook} does not.
 */
public interface Borrowable {
    String getIsbn();

    String getTitle();
}
