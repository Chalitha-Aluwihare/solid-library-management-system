package interfaces;

/** Identifies a catalogue item that can be checked out. */
public interface Borrowable {
    String getIsbn();

    String getTitle();
}
