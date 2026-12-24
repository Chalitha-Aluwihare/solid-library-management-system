package interfaces;

/**
 * ISP — Item capability interface for digital items that can be downloaded.
 *
 * <p>Only {@code EBook} implements this interface; {@code PrintedBook} does not.
 */
public interface Downloadable {
    String getDownloadLabel();
}
