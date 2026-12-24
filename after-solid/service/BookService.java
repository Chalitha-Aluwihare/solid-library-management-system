package service;

import interfaces.CatalogueOperations;
import interfaces.Reservable;
import items.LibraryItem;
import repo.LibraryDatabase;

/** Manages catalogue entries and prevents removal of borrowed or reserved copies. */
public class BookService implements CatalogueOperations {
    private final LibraryDatabase db;

    public BookService(LibraryDatabase db) {
        this.db = db;
    }

    @Override
    public void addItem(LibraryItem item) {
        if (item == null) {
            throw new IllegalArgumentException("A catalogue item is required.");
        }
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
}
