package interfaces;

/** Handles requests to read an item on site. */
public interface ReadingOperations {
    void readItem(String memberId, String isbn);
}
