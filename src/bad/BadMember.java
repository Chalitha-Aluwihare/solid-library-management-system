package bad;

/**
 * Initial non-SOLID baseline member base class.
 *
 * <p><strong>LSP Violation:</strong> {@code BadMember} implies that every member can borrow books.
 * When {@link BadGuestMember} extends it and throws {@link UnsupportedOperationException}, callers
 * holding a {@code BadMember} reference can crash at runtime.
 */
public class BadMember {
    protected final String memberId;
    protected final String name;
    protected final String memberType;

    public BadMember(String memberId, String name, String memberType) {
        this.memberId = memberId;
        this.name = name;
        this.memberType = memberType;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getName() {
        return name;
    }

    public String getMemberType() {
        return memberType;
    }

    public void borrowBook(String bookTitle) {
        System.out.println("[BAD] " + name + " (" + memberType + ") borrowed: " + bookTitle);
    }
}
