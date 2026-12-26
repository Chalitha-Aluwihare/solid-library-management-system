package interfaces;

public interface Reservable {
    String getReservedBy();

    void setReservedBy(String memberId);

    boolean isReserved();
}
