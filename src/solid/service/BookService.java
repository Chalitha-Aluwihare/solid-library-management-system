package solid.service;

import solid.interfaces.IBookManager;
import solid.model.Book;
import solid.repo.IBookRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Service handling book catalog operations only.
 *
 * <p><strong>SRP:</strong> Only changes when catalog rules change (e.g., ISBN validation or
 * duplicate handling).<br>
 * <strong>ISP:</strong> Implements {@link IBookManager} rather than a monolithic interface.<br>
 * <strong>DIP:</strong> Depends on {@link IBookRepository} injected through the constructor.
 */
public class BookService implements IBookManager {

    private final IBookRepository bookRepository;

    public BookService(IBookRepository bookRepository) {
        this.bookRepository = Objects.requireNonNull(bookRepository, "IBookRepository must not be null.");
    }

    @Override
    public void addBook(Book book) {
        if (book == null) {
            throw new IllegalArgumentException("Book must not be null.");
        }
        if (bookRepository.findByIsbn(book.getIsbn()).isPresent()) {
            throw new IllegalArgumentException("Book with ISBN already exists: " + book.getIsbn());
        }
        bookRepository.save(book);
    }

    @Override
    public boolean removeBook(String isbn) {
        if (isbn == null || isbn.trim().isEmpty()) {
            return false;
        }
        Optional<Book> existing = bookRepository.findByIsbn(isbn.trim());
        if (existing.isPresent() && !existing.get().isAvailable()) {
            throw new IllegalStateException("Cannot remove a currently borrowed book: " + isbn.trim());
        }
        return bookRepository.deleteByIsbn(isbn.trim());
    }

    @Override
    public Optional<Book> findBookByIsbn(String isbn) {
        return bookRepository.findByIsbn(isbn);
    }

    @Override
    public List<Book> getAllBooks() {
        return bookRepository.findAllBooks();
    }
}
