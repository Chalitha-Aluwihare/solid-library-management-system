package service;

import interfaces.CatalogueOperations;
import interfaces.Reservable;
import items.LibraryItem;
import repo.LibraryDatabase;

/**
 * ISP — Implements {@link CatalogueOperations} only.
 *
 * <p>Catalogue clients never depend on lending, downloads, messaging, or reporting.
 */
public class CatalogueService implements CatalogueOperations {
    private final LibraryDatabase db;

    public CatalogueService(LibraryDatabase db) {
        this.db = db;
    }

    @Override
    public void addItem(LibraryItem item) {
        if (db.getItems().putIfAbsent(item.getIsbn(), item) != null) {
            throw new IllegalArgumentException("Duplicate ISBN: " + item.getIsbn());
        }
    }

    @Override
    public void removeItem(String isbn) {
        LibraryItem item = findItem(isbn);
        boolean reserved = item instanceof Reservable && ((Reservable) item).isReserved();
        if (db.findActiveLoan(item) != null || reserved) {
            throw new IllegalStateException("Cannot remove a borrowed or reserved item.");
        }
        db.getItems().remove(isbn);
    }

    @Override
    public LibraryItem findItem(String isbn) {
        LibraryItem item = db.getItems().get(isbn);
        if (item == null) {
            throw new IllegalArgumentException("Unknown ISBN: " + isbn);
        }
        return item;
    }

    @Override
    public void printCatalogue() {
        for (LibraryItem item : db.getItems().values()) {
            String status = item.getDefaultStatus();
            if (db.findActiveLoan(item) != null) {
                status = "On loan";
            }
            if (item instanceof Reservable && ((Reservable) item).isReserved()) {
                status += ", reserved";
            }
            System.out.println(item.getIsbn() + " | " + item.getTitle() + " by "
                    + item.getAuthor() + " | " + status);
        }
    }
}
