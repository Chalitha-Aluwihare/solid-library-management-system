package interfaces;

/** Handles digital download requests from registered readers. */
public interface DownloadOperations {
    void downloadItem(String memberId, String isbn);
}
