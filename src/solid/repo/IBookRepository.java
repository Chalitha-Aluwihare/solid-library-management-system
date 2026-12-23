package solid.repo;

import solid.model.Book;

import java.util.List;
import java.util.Optional;

/**
 * Persistence abstraction for {@link Book} records.
 *
 * <p><strong>ISP &amp; DIP:</strong> {@code BookService} and {@code LoanService} depend only on
 * book persistence operations rather than a concrete database driver class.
 */
public interface IBookRepository {
    void save(Book book);

    boolean deleteByIsbn(String isbn);

    Optional<Book> findByIsbn(String isbn);

    List<Book> findAllBooks();
}
