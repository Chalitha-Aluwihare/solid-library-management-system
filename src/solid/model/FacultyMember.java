package solid.model;

/**
 * Faculty patron allowed to borrow up to 10 books for 30 days each.
 *
 * <p><strong>LSP:</strong> Fully honors both {@link Member} and {@link BorrowingMember} contracts.
 */
public class FacultyMember extends BorrowingMember {

    public static final int DEFAULT_BORROW_LIMIT = 10;
    public static final int DEFAULT_LOAN_DURATION_DAYS = 30;

    public FacultyMember(String memberId, String name, String email, String phone) {
        super(memberId, name, email, phone, DEFAULT_BORROW_LIMIT, DEFAULT_LOAN_DURATION_DAYS);
    }

    @Override
    public String getMemberType() {
        return "Faculty";
    }
}
