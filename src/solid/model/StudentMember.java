package solid.model;

/**
 * Student patron allowed to borrow up to 3 books for 14 days each.
 *
 * <p><strong>LSP:</strong> Fully honors both {@link Member} and {@link BorrowingMember} contracts.
 */
public class StudentMember extends BorrowingMember {

    public static final int DEFAULT_BORROW_LIMIT = 3;
    public static final int DEFAULT_LOAN_DURATION_DAYS = 14;

    public StudentMember(String memberId, String name, String email, String phone) {
        super(memberId, name, email, phone, DEFAULT_BORROW_LIMIT, DEFAULT_LOAN_DURATION_DAYS);
    }

    @Override
    public String getMemberType() {
        return "Student";
    }
}
