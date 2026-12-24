package interfaces;

/** Places a hold on a copy currently on loan. */
public interface ReservationOperations {
    void reserveItem(String memberId, String isbn);
}
