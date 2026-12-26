package interfaces;

import items.LibraryItem;

public interface CatalogueOperations {
    void addItem(LibraryItem item);

    void removeItem(String isbn);

    LibraryItem findItem(String isbn);

    void printCatalogue();
}
