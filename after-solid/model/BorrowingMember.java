package model;

public abstract class BorrowingMember extends Member {
    protected BorrowingMember(String id, String name, String email, String phone, String channel) {
        super(id, name, email, phone, channel);
    }

    public abstract int getBorrowLimit();

    public abstract int getLoanPeriodDays();
}
