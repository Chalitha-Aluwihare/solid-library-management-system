package interfaces;

/**
 * ISP — Segregated digital download contract extracted from {@code LibraryOperations}.
 *
 * <p>Only e-book portal clients depend on download operations.
 */
public interface DownloadOperations {
    void downloadItem(String memberId, String isbn);
}
