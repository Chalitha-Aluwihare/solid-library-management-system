package model;

/**
 * Guest member with reading-room access only.
 */
public class GuestMember extends Member {
    private final String passId;

    public GuestMember(String id, String name, String email, String phone, String passId) {
        super(id, name, "GUEST", email, phone, "EMAIL");
        this.passId = requireText(passId, "Pass ID");
    }

    public String getPassId() {
        return passId;
    }

    @Override
    public boolean canBorrow() {
        return false;
    }
}
