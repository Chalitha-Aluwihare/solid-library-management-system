package solid.model;

/**
 * Visiting guest with reading-room access only.
 *
 * <p><strong>LSP:</strong> Extends {@link Member} directly rather than {@link BorrowingMember}.
 * As a result, a {@code GuestMember} can be registered and notified anywhere a {@code Member} is
 * expected, while the compiler prevents passing it to borrowing APIs that require a
 * {@link BorrowingMember}. No {@link UnsupportedOperationException} is ever needed.
 */
public class GuestMember extends Member {

    private final String accessPassId;

    public GuestMember(String memberId, String name, String email, String phone, String accessPassId) {
        super(memberId, name, email, phone);
        if (accessPassId == null || accessPassId.trim().isEmpty()) {
            throw new IllegalArgumentException("Access pass ID must not be blank.");
        }
        this.accessPassId = accessPassId.trim();
    }

    public String getAccessPassId() {
        return accessPassId;
    }

    public boolean canAccessReadingRoom() {
        return true;
    }

    @Override
    public String getMemberType() {
        return "Guest";
    }
}
