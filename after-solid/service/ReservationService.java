package service;

import interfaces.CatalogueOperations;
import interfaces.MemberOperations;
import interfaces.NotificationSender;
import interfaces.Reservable;
import interfaces.ReservationOperations;
import items.LibraryItem;
import model.BorrowingMember;
import model.Loan;
import model.Member;
import repo.LibraryDatabase;

/**
 * ISP — Implements {@link ReservationOperations} only.
 */
public class ReservationService implements ReservationOperations {
    private final LibraryDatabase db;
    private final MemberOperations members;
    private final CatalogueOperations catalogue;
    private final NotificationSender notifier;

    public ReservationService(
            LibraryDatabase db,
            MemberOperations members,
            CatalogueOperations catalogue,
            NotificationSender notifier) {
        this.db = db;
        this.members = members;
        this.catalogue = catalogue;
        this.notifier = notifier;
    }

    @Override
    public void reserveItem(String memberId, String isbn) {
        Member member = members.findMember(memberId);
        LibraryItem item = catalogue.findItem(isbn);
        if (!(member instanceof BorrowingMember) || !(item instanceof Reservable)) {
            throw new IllegalStateException("Only a borrowing member can reserve a printed copy.");
        }
        Loan current = db.findActiveLoan(item);
        if (current == null || current.getMember() == member) {
            throw new IllegalStateException("Only another borrower's printed copy can be reserved.");
        }
        Reservable reservable = (Reservable) item;
        if (reservable.isReserved()) {
            throw new IllegalStateException("This copy is already reserved.");
        }
        reservable.setReservedBy(member.getId());
        notifier.sendNotification(member, "Reserved " + item.getTitle() + ".");
    }
}
