package solid.interfaces;

import solid.model.Book;
import solid.model.BorrowingMember;
import solid.model.Loan;

import java.time.LocalDate;
import java.util.List;

/**
 * Role-specific interface for borrowing and returning books.
 *
 * <p><strong>ISP &amp; LSP:</strong> Clients focused on circulation depend only on loan operations,
 * and accepting {@link BorrowingMember} enforces at compile time that non-borrowing members such
 * as {@code GuestMember} cannot be passed to checkout paths.
 */
public interface ILoanProcessor {
    Loan borrowBook(BorrowingMember member, Book book, LocalDate borrowDate);

    Loan returnBook(String loanId, LocalDate returnDate);

    List<Loan> getActiveLoans();

    List<Loan> getAllLoans();
}
