package interfaces;

import items.LibraryItem;

/**
 * ISP — Segregated catalogue contract extracted from {@code LibraryOperations}.
 *
 * <p>Catalogue clients only depend on managing and inspecting library items, without being forced
 * to depend on lending, download, reservation, messaging, or reporting operations.
 */
public interface CatalogueOperations {
    void addItem(LibraryItem item);

    void removeItem(String isbn);

    LibraryItem findItem(String isbn);

    void printCatalogue();
}
