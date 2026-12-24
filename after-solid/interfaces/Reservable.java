package interfaces;

/** Tracks the member holding a reservation on a copy. */
public interface Reservable {
    String getReservedBy();

    void setReservedBy(String memberId);

    boolean isReserved();
}
