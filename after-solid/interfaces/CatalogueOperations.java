package interfaces;

import items.LibraryItem;

/** Manages catalogue entries by ISBN. */
public interface CatalogueOperations {
    void addItem(LibraryItem item);

    void removeItem(String isbn);

    LibraryItem findItem(String isbn);
}
