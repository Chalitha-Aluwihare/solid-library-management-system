package interfaces;

/**
 * ISP — Item capability interface for physical copies that can be placed on hold/reserved.
 *
 * <p>Only {@code PrintedBook} implements this interface; {@code EBook} does not.
 */
public interface Reservable {
    String getReservedBy();

    void setReservedBy(String memberId);

    boolean isReserved();
}
