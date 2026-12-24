package service;

import interfaces.CatalogueOperations;
import interfaces.DownloadOperations;
import interfaces.Downloadable;
import interfaces.MemberOperations;
import items.LibraryItem;
import model.Member;

/**
 * ISP — Implements {@link DownloadOperations} only.
 *
 * <p>Uses the narrow {@link Downloadable} item capability instead of inspecting a flag on a god class.
 */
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
        if (!(item instanceof Downloadable) || !member.canBorrow()) {
            throw new IllegalStateException("Downloads require an e-book and a borrowing member.");
        }
        Downloadable downloadable = (Downloadable) item;
        System.out.println("Download preview: " + member.getName() + " - " + downloadable.getDownloadLabel());
    }
}
