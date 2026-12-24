package service;

import interfaces.CatalogueOperations;
import interfaces.MemberOperations;
import interfaces.ReadingOperations;
import items.LibraryItem;
import model.GuestMember;
import model.Member;
import repo.LibraryDatabase;

/**
 * ISP — Implements {@link ReadingOperations} only.
 */
public class ReadingRoomService implements ReadingOperations {
    private final LibraryDatabase db;
    private final MemberOperations members;
    private final CatalogueOperations catalogue;

    public ReadingRoomService(
            LibraryDatabase db,
            MemberOperations members,
            CatalogueOperations catalogue) {
        this.db = db;
        this.members = members;
        this.catalogue = catalogue;
    }

    @Override
    public void readItem(String memberId, String isbn) {
        Member member = members.findMember(memberId);
        LibraryItem item = catalogue.findItem(isbn);
        if (db.findActiveLoan(item) != null) {
            throw new IllegalStateException("This copy is on loan.");
        }
        String pass = member instanceof GuestMember ? " (" + ((GuestMember) member).getPassId() + ")" : "";
        System.out.println(member.getName() + pass + " reads " + item.getTitle() + " in the reading room.");
    }
}
