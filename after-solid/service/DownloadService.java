package service;

import interfaces.CatalogueOperations;
import interfaces.DownloadOperations;
import interfaces.Downloadable;
import interfaces.MemberOperations;
import items.LibraryItem;
import model.BorrowingMember;
import model.Member;

/** Checks download eligibility and prints a preview. */
public class DownloadService implements DownloadOperations {
    private final MemberOperations members;
    private final CatalogueOperations catalogue;

    public DownloadService(MemberOperations members, CatalogueOperations catalogue) {
        this.members = members;
        this.catalogue = catalogue;
    }

    @Override
    public void downloadItem(String memberId, String isbn) {
        Member member = members.findMember(memberId);
        LibraryItem item = catalogue.findItem(isbn);
        if (!(item instanceof Downloadable) || !(member instanceof BorrowingMember)) {
            throw new IllegalStateException("Downloads require an e-book and a borrowing member.");
        }
        Downloadable downloadable = (Downloadable) item;
        System.out.println("Download preview: " + member.getName() + " - " + downloadable.getDownloadLabel());
    }
}
