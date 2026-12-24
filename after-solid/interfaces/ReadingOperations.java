package interfaces;

/**
 * ISP — Segregated reading-room contract extracted from {@code LibraryOperations}.
 *
 * <p>Reading-room clients do not need checkout, fine, download, or report methods.
 */
public interface ReadingOperations {
    void readItem(String memberId, String isbn);
}
