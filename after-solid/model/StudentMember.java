package model;

public class StudentMember extends BorrowingMember {
    public StudentMember(String id, String name, String email, String phone, String channel) {
        super(id, name, email, phone, channel);
    }

    @Override
    public String getType() {
        return "STUDENT";
    }

    @Override
    public int getBorrowLimit() {
        return 3;
    }

    @Override
    public int getLoanPeriodDays() {
        return 14;
    }
}
