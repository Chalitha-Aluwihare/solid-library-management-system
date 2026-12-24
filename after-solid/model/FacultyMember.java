package model;

public class FacultyMember extends BorrowingMember {
    public FacultyMember(String id, String name, String email, String phone, String channel) {
        super(id, name, email, phone, channel);
    }

    @Override
    public String getType() {
        return "FACULTY";
    }

    @Override
    public int getBorrowLimit() {
        return 10;
    }

    @Override
    public int getLoanPeriodDays() {
        return 30;
    }
}
