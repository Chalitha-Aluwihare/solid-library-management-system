package solid.repo;

import solid.model.Book;
import solid.model.Member;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Simulated MySQL repository implementing both {@link IBookRepository} and {@link IMemberRepository}.
 *
 * <p><strong>DIP &amp; ISP:</strong> Although one concrete class backs both tables (simulating a
 * shared MySQL database without requiring an external JDBC server), callers receive it typed strictly
 * as {@link IBookRepository} or {@link IMemberRepository}, keeping services decoupled from MySQL.
 */
public class MySQLDatabaseRepository implements IBookRepository, IMemberRepository {

    private final Map<String, Book> booksTable = new LinkedHashMap<String, Book>();
    private final Map<String, Member> membersTable = new LinkedHashMap<String, Member>();

    @Override
    public void save(Book book) {
        if (book == null) {
            throw new IllegalArgumentException("Book must not be null.");
        }
        booksTable.put(book.getIsbn(), book);
        System.out.println("[MySQL] Saved book: " + book.getIsbn() + " - " + book.getTitle());
    }

    @Override
    public boolean deleteByIsbn(String isbn) {
        if (isbn == null || isbn.trim().isEmpty()) {
            return false;
        }
        Book removed = booksTable.remove(isbn.trim());
        if (removed != null) {
            System.out.println("[MySQL] Deleted book: " + removed.getIsbn());
            return true;
        }
        return false;
    }

    @Override
    public Optional<Book> findByIsbn(String isbn) {
        if (isbn == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(booksTable.get(isbn.trim()));
    }

    @Override
    public List<Book> findAllBooks() {
        return Collections.unmodifiableList(new ArrayList<Book>(booksTable.values()));
    }

    @Override
    public void save(Member member) {
        if (member == null) {
            throw new IllegalArgumentException("Member must not be null.");
        }
        membersTable.put(member.getMemberId(), member);
        System.out.println("[MySQL] Saved member: " + member.getMemberId()
                + " - " + member.getName() + " (" + member.getMemberType() + ")");
    }

    @Override
    public Optional<Member> findById(String memberId) {
        if (memberId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(membersTable.get(memberId.trim()));
    }

    @Override
    public List<Member> findAllMembers() {
        return Collections.unmodifiableList(new ArrayList<Member>(membersTable.values()));
    }
}
