package solid.model;

/**
 * Base abstraction for all registered library members (students, faculty, and guests).
 *
 * <p><strong>LSP:</strong> Intentionally exposes only identity and contact details shared by every
 * member type. Borrowing operations are pushed down to {@link BorrowingMember} so non-borrowing
 * subtypes such as {@link GuestMember} never inherit a contract they must refuse with an exception.
 */
public abstract class Member {

    private final String memberId;
    private final String name;
    private final String email;
    private final String phone;

    protected Member(String memberId, String name, String email, String phone) {
        if (memberId == null || memberId.trim().isEmpty()) {
            throw new IllegalArgumentException("Member ID must not be blank.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Member name must not be blank.");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email must not be blank.");
        }
        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("Phone must not be blank.");
        }
        this.memberId = memberId.trim();
        this.name = name.trim();
        this.email = email.trim();
        this.phone = phone.trim();
    }

    public String getMemberId() {
        return memberId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    /**
     * Returns the human-readable category of this member (e.g., {@code Student}, {@code Faculty},
     * or {@code Guest}).
     */
    public abstract String getMemberType();

    @Override
    public String toString() {
        return String.format("%s [%s] (%s)", name, memberId, getMemberType());
    }
}
