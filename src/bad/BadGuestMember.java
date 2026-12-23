package bad;

/**
 * Subclass that breaks the base class contract of {@link BadMember}.
 *
 * <p><strong>LSP Violation:</strong> Guests are only allowed reading-room access, so overriding
 * {@link #borrowBook(String)} to throw an exception violates substitutability.
 */
public class BadGuestMember extends BadMember {

    public BadGuestMember(String memberId, String name) {
        super(memberId, name, "GUEST");
    }

    @Override
    public void borrowBook(String bookTitle) {
        throw new UnsupportedOperationException(
                "Guest members cannot borrow books (attempted: " + bookTitle + ")."
        );
    }
}
