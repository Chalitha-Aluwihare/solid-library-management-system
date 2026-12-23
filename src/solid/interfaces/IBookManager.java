package solid.interfaces;

import solid.model.Book;

import java.util.List;
import java.util.Optional;

/**
 * Role-specific interface for library catalog management.
 *
 * <p><strong>ISP:</strong> Replaces the book methods formerly bundled inside the monolithic
 * {@code ILibraryOperations} interface so catalog clients never depend on loan, notification, or
 * reporting operations.
 */
public interface IBookManager {
    void addBook(Book book);

    boolean removeBook(String isbn);

    Optional<Book> findBookByIsbn(String isbn);

    List<Book> getAllBooks();
}
