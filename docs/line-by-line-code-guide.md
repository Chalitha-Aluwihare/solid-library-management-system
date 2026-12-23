# Simple English Line-by-Line Code Guide

This guide explains **every Java file and every important line of code** in the `solid-library-management-system` project using simple English.

---

## 0. Big Picture (How This Project Works)

Think of a real university library:
- **Books** sit on shelves (`Book`).
- **People** visit the library (`Member` — `StudentMember`, `FacultyMember`, `GuestMember`).
- **Loans** record who took which book and when it must come back (`Loan`).
- **Storage** remembers books, people, and loans (`MySQLDatabaseRepository`, `InMemoryLoanRepository`).
- **Fine Rules** decide how much money to charge for late books (`StandardFineCalculator`, `FacultyFineCalculator`, `GracePeriodFineCalculator`).
- **Messages** tell people about borrowing and returning (`EmailNotificationSender`, `SMSNotificationSender`, `PushNotificationSender`).
- **Managers / Services** do the actual jobs (`BookService`, `MemberService`, `LoanService`).
- **Main** puts all the pieces together and runs the demo (`Main.java`).

```text
Main.java (connects everything)
   ├── BookService    ──> IBookRepository   ──> MySQLDatabaseRepository
   ├── MemberService  ──> IMemberRepository ──> MySQLDatabaseRepository
   └── LoanService    ──> IBookRepository   ──> MySQLDatabaseRepository
                      ──> IMemberRepository ──> MySQLDatabaseRepository
                      ──> ILoanRepository   ──> InMemoryLoanRepository
                      ──> IFineCalculator   ──> Standard / Faculty / GracePeriod
                      ──> INotificationSender ──> Email / SMS / Push
```

---

## 1. Quick Java Words Cheat Sheet

If any Java keyword looks confusing, check this table:

| Java Keyword / Symbol | Simple English Meaning |
| :--- | :--- |
| `package solid.model;` | The folder address where this file lives. |
| `import solid.model.Book;` | "Bring in the `Book` class from that folder so I can use it here." |
| `public` | Everyone in the project can see and use it. |
| `private` | Only **this** class can see and use it (protects data). |
| `protected` | This class and its child classes (`extends`) can use it. |
| `final` | Cannot be changed after it is set once. |
| `static` | Belongs to the class itself, not to one single object. |
| `abstract` | An incomplete parent blueprint — you cannot do `new Member()`, only `new StudentMember()`. |
| `extends` | "Is a child of" (inherits code from a parent class). |
| `implements` | "Promises to follow the rules of" an `interface`. |
| `interface` | A list of method rules (contract) without the actual code inside. |
| `void` | This method does an action and gives **no value** back. |
| `return x;` | Give the value `x` back to whoever called this method. |
| `this.name = name;` | Save the input `name` into this object's own `name` variable. |
| `@Override` | Tells Java: "I am replacing/filling in a method from my parent class or interface." |
| `throw new ...Exception(...)` | Stop immediately and report an error/problem. |
| `try { ... } catch (...) { ... }` | Try running code; if that specific error happens, handle it safely instead of crashing. |
| `Optional<Book>` | A box that either holds a `Book` or is empty (avoids `null` crashes). |
| `List<Book>` / `Map<K, V>` | A list of items / a dictionary that finds values by a key (like ISBN → Book). |
| `Objects.requireNonNull(x, msg)` | Check that `x` is not `null`; if it is, stop with `NullPointerException`. |
| `LocalDate` | A calendar date without time (example: `2026-12-01`). |
| `() -> doSomething()` | A short unnamed function (lambda) used to pass an action as an argument. |

---

## 2. Part A — The Bad (Non-SOLID) Baseline (`src/bad/`)

These 5 files show the **messy way** first, so you can clearly compare it against the clean SOLID version.

### 2.1 `src/bad/BadMember.java`
| Code | What it means in simple English |
| :--- | :--- |
| `package bad;` | This file belongs to the `bad` folder/package. |
| `public class BadMember {` | Creates a member blueprint for the bad version. |
| `protected final String memberId;` | Stores the member's ID (cannot change; child classes can see it). |
| `protected final String name;` | Stores the member's full name. |
| `protected final String memberType;` | Stores a text label like `"STUDENT"`, `"FACULTY"`, or `"GUEST"`. |
| `public BadMember(String memberId, String name, String memberType)` | Constructor: runs when you create a `new BadMember(...)`. |
| `this.memberId = memberId;` (and `name`, `memberType`) | Saves the passed-in values into the object. |
| `public String getMemberId() { return memberId; }` | Gives back the member ID. Same idea for `getName()` and `getMemberType()`. |
| `public void borrowBook(String bookTitle) { System.out.println(...); }` | Assumes **every** `BadMember` can borrow books — **this causes the LSP bug!** |

### 2.2 `src/bad/BadGuestMember.java`
| Code | What it means in simple English |
| :--- | :--- |
| `public class BadGuestMember extends BadMember` | A guest is forced to be a child of `BadMember`. |
| `super(memberId, name, "GUEST");` | Calls the parent constructor and sets `memberType` to `"GUEST"`. |
| `@Override public void borrowBook(String bookTitle)` | Replaces the parent's `borrowBook` method. |
| `throw new UnsupportedOperationException(...)` | **LSP VIOLATION:** Guests cannot borrow, so calling `borrowBook` **crashes the program** at runtime! |

### 2.3 `src/bad/ILibraryOperations.java`
| Code | What it means in simple English |
| :--- | :--- |
| `public interface ILibraryOperations` | A huge "fat" interface with **10 unrelated jobs** mixed together (**ISP VIOLATION**). |
| `addBook`, `removeBook` | Book catalog jobs. |
| `registerMember` | Member signup job. |
| `borrowBook`, `returnBook` | Loan checkout/return jobs. |
| `calculateFine` | Fine math job. |
| `sendEmailNotification`, `sendSMSNotification` | Messaging jobs. |
| `saveToMySQLDatabase` | Database storage job. |
| `generateMonthlyReport` | Reporting job. |

### 2.4 `src/bad/LibrarySystemBad.java` (The "God Class")
| Code | What it means in simple English |
| :--- | :--- |
| `public class LibrarySystemBad implements ILibraryOperations` | One giant class trying to do **everything** (**SRP + ISP violations**). |
| `private final Map<String, String> books = new HashMap<String, String>();` | Stores books using `ISBN -> "Title by Author"`. |
| `private final Map<String, BadMember> members = new HashMap<String, BadMember>();` | Stores members using `memberId -> BadMember`. |
| `private final List<String> activeLoans = new ArrayList<String>();` | Stores borrowed records as plain text like `"M001:ISBN-101"`. |
| `addBook(...)` | Puts the book in the map, then calls `saveToMySQLDatabase(...)` (**DIP violation:** locked to MySQL). |
| `removeBook(String isbn)` | Removes the book from the map and logs a MySQL delete. |
| `registerMember(BadMember member)` | Saves the member in the map and logs a MySQL save. |
| `borrowBook(String memberId, String isbn)` | Looks up member & book. If missing, prints an error and returns. Otherwise calls `member.borrowBook(...)` — **crashes if the member is a `BadGuestMember` (LSP violation)!** Then adds the loan and hardcodes email sending. |
| `returnBook(String memberId, String isbn, int daysLate)` | Removes loan text, calls `calculateFine(...)`, prints receipt, and hardcodes SMS sending. |
| `calculateFine(String memberType, int daysLate)` | If `daysLate <= 0`, fine is `0.0`. Otherwise uses `if / else if` for `"STUDENT"` (50/day), `"FACULTY"` (20/day), `"GUEST"` (100/day). **OCP violation:** adding a new rule means editing this method! |
| `sendEmailNotification(...)` / `sendSMSNotification(...)` | Hardcoded print statements for Email and SMS (**SRP + DIP violations**). |
| `saveToMySQLDatabase(String record)` | Hardcoded MySQL print statement (**DIP violation**). |
| `generateMonthlyReport()` | Prints counts of books, members, and active loans (**ISP + SRP violations**). |

### 2.5 `src/bad/MainBad.java`
| Code | What it means in simple English |
| :--- | :--- |
| `public static void main(String[] args)` | Starting point when you run `java -cp out bad.MainBad`. |
| `LibrarySystemBad system = new LibrarySystemBad();` | Creates the one giant baseline object. |
| `system.addBook(...)` | Adds 2 books (`ISBN-101`, `ISBN-102`). |
| `new BadMember(...)` / `new BadGuestMember(...)` | Creates 1 student, 1 faculty, and 1 guest. |
| `system.registerMember(...)` | Registers all three. |
| `system.borrowBook("M001", "ISBN-101")` / `("M002", "ISBN-102")` | Student and faculty borrow successfully. |
| `system.returnBook(..., 4)` | Returns both 4 days late (shows hardcoded `200.00` and `80.00` fines). |
| `try { system.borrowBook("M003", "ISBN-101"); } catch (UnsupportedOperationException ex)` | Tries to borrow with the guest member — **catches the LSP crash** and prints it! |
| `system.generateMonthlyReport();` | Calls the unrelated report method on the same God class. |

---

## 3. Part B — Domain Models (`src/solid/model/`)

Models represent the **things** in the library (books, members, loans). They follow **SRP** (hold data & basic rules only) and **LSP** (safe parent/child design).

### 3.1 `src/solid/model/Book.java`
| Code | What it means in simple English |
| :--- | :--- |
| `private final String isbn, title, author;` | Every book has a fixed ISBN, title, and author that cannot change later. |
| `private boolean available;` | Tracks whether the book is on the shelf (`true`) or borrowed (`false`). |
| `public Book(String isbn, String title, String author)` | Constructor that creates a book. |
| `if (isbn == null \|\| isbn.trim().isEmpty()) throw new IllegalArgumentException(...)` | Safety check: rejects empty/blank ISBN, title, or author. |
| `this.isbn = isbn.trim();` (and `title`, `author`) | Removes extra spaces and saves the values. |
| `this.available = true;` | A brand-new book starts as available. |
| `getIsbn()`, `getTitle()`, `getAuthor()`, `isAvailable()` | Read-only getters so other classes can inspect the book. |
| `markAsBorrowed()` | If already borrowed (`!available`), throws `IllegalStateException`. Otherwise sets `available = false`. |
| `markAsReturned()` | Sets `available = true` so the book can be borrowed again. |
| `toString()` | Returns a neat summary like `"Madol Doova (ISBN-101) by Martin Wickramasinghe [Available]"`. |

### 3.2 `src/solid/model/Member.java`
| Code | What it means in simple English |
| :--- | :--- |
| `public abstract class Member` | Parent blueprint shared by **all** members (students, faculty, **and** guests). You cannot create `new Member()` directly. |
| `private final String memberId, name, email, phone;` | Shared personal/contact details for every member. |
| `protected Member(String memberId, String name, String email, String phone)` | Constructor called only by child classes (`super(...)`). Checks none of the 4 fields are blank. |
| `getMemberId()`, `getName()`, `getEmail()`, `getPhone()` | Read-only getters. |
| `public abstract String getMemberType();` | Every child class **must** say what type it is (`"Student"`, `"Faculty"`, or `"Guest"`). |
| Notice what is **NOT** here! | **There is NO `borrowBook()` method!** That fixes the LSP bug from `BadMember`. |
| `toString()` | Returns `"Amaya Perera [S001] (Student)"`. |

### 3.3 `src/solid/model/BorrowingMember.java`
| Code | What it means in simple English |
| :--- | :--- |
| `public abstract class BorrowingMember extends Member` | Child blueprint **only** for members who are allowed to borrow books. |
| `private final int borrowLimit;` | Maximum books this member can hold at the same time. |
| `private final int loanDurationDays;` | How many days they can keep a book before it is overdue. |
| `private int activeLoanCount;` | How many books this member currently has out (starts at `0`). |
| Constructor validation | Calls `super(...)`, then checks `borrowLimit > 0` and `loanDurationDays > 0`. |
| `getBorrowLimit()`, `getLoanDurationDays()`, `getActiveLoanCount()` | Read-only getters. |
| `public boolean canBorrow() { return activeLoanCount < borrowLimit; }` | Returns `true` if the member still has room to borrow another book. |
| `public void incrementActiveLoans()` | If limit is already reached, throws `IllegalStateException`. Otherwise adds `1` to `activeLoanCount`. |
| `public void decrementActiveLoans()` | If count is already `0`, throws `IllegalStateException`. Otherwise subtracts `1`. |

### 3.4 `src/solid/model/StudentMember.java`
| Code | What it means in simple English |
| :--- | :--- |
| `public class StudentMember extends BorrowingMember` | A student **is a** borrowing member. |
| `DEFAULT_BORROW_LIMIT = 3;` | Students can borrow up to **3** books at once. |
| `DEFAULT_LOAN_DURATION_DAYS = 14;` | Students can keep each book for **14** days. |
| `super(memberId, name, email, phone, DEFAULT_BORROW_LIMIT, DEFAULT_LOAN_DURATION_DAYS);` | Passes those limits up to `BorrowingMember`. |
| `getMemberType()` | Returns `"Student"`. |

### 3.5 `src/solid/model/FacultyMember.java`
| Code | What it means in simple English |
| :--- | :--- |
| `public class FacultyMember extends BorrowingMember` | A lecturer/faculty member **is a** borrowing member. |
| `DEFAULT_BORROW_LIMIT = 10;` | Faculty can borrow up to **10** books at once. |
| `DEFAULT_LOAN_DURATION_DAYS = 30;` | Faculty can keep each book for **30** days. |
| `getMemberType()` | Returns `"Faculty"`. |

### 3.6 `src/solid/model/GuestMember.java`
| Code | What it means in simple English |
| :--- | :--- |
| `public class GuestMember extends Member` | Extends `Member` directly — **NOT** `BorrowingMember`! So Java's compiler **stops** anyone from passing a guest to `borrowBook(...)`. Zero runtime crashes! |
| `private final String accessPassId;` | Stores the guest's reading-room pass ID (checked non-blank). |
| `getAccessPassId()` | Returns the pass ID. |
| `canAccessReadingRoom()` | Returns `true` (guests can read inside the library). |
| `getMemberType()` | Returns `"Guest"`. |

### 3.7 `src/solid/model/Loan.java`
| Code | What it means in simple English |
| :--- | :--- |
| `loanId`, `book`, `member`, `borrowDate`, `dueDate` | Fixed details created when a book is borrowed. |
| `returnDate`, `fineAmount` | Filled in later when the book is returned (`returnDate` is `null` while still active). |
| Constructor checks | Rejects blank ID, `null` book/member/dates, or a `dueDate` earlier than `borrowDate`. |
| `isReturned()` | Returns `true` if `returnDate != null`. |
| `getOverdueDays(LocalDate asOfDate)` | Uses `ChronoUnit.DAYS.between(dueDate, asOfDate)` to count days late. `Math.max(0L, days)` ensures early returns give `0`, not a negative number. |
| `completeReturn(LocalDate returnDate, double fineAmount)` | Blocks double returns (`isReturned()`), rejects `null` date, rejects returning before `borrowDate`, rejects negative fine, then saves `returnDate` and `fineAmount`. |
| `toString()` | Formats active loans as `"LN-003 \| Amaya Perera -> Amba Yaluwo \| Active (Due: 2026-12-15)"` and returned loans with date & fine. |

---

## 4. Part C — Interfaces / Contracts (`src/solid/interfaces/` & `src/solid/repo/`)

These small, focused interfaces fix **ISP** (no fat interface) and power **DIP** (services depend on these rules, not concrete classes).

| File | Method Rules | Why it exists |
| :--- | :--- | :--- |
| `src/solid/interfaces/IBookManager.java` | `addBook`, `removeBook`, `findBookByIsbn`, `getAllBooks` | Only catalog actions for `BookService`. |
| `src/solid/interfaces/IMemberManager.java` | `registerMember`, `findMemberById`, `getAllMembers` | Only member actions for `MemberService`. |
| `src/solid/interfaces/ILoanProcessor.java` | `borrowBook(BorrowingMember, Book, LocalDate)`, `returnBook(String, LocalDate)`, `getActiveLoans`, `getAllLoans` | Only loan actions for `LoanService`. Taking `BorrowingMember` enforces LSP at compile time! |
| `src/solid/interfaces/IFineCalculator.java` | `calculateFine(long overdueDays)`, `getPolicyName()` | Contract for any fine calculation rule (OCP + DIP). |
| `src/solid/interfaces/INotificationSender.java` | `sendNotification(Member, String)`, `getChannelName()` | Contract for any message channel (OCP + DIP). |
| `src/solid/interfaces/ILoanRepository.java` | `save`, `findById`, `findAll`, `findActiveLoans`, `findByMemberId` | Storage rules for loans (DIP). |
| `src/solid/repo/IBookRepository.java` | `save(Book)`, `deleteByIsbn`, `findByIsbn`, `findAllBooks` | Storage rules for books only (ISP + DIP). |
| `src/solid/repo/IMemberRepository.java` | `save(Member)`, `findById`, `findAllMembers` | Storage rules for members only (ISP + DIP). |

> **Why `findAllBooks()` and `findAllMembers()` have different names:** Because `MySQLDatabaseRepository` implements **both** `IBookRepository` and `IMemberRepository`. In Java, one class cannot have two zero-argument `findAll()` methods with different generic return types (`List<Book>` vs `List<Member>`).

---

## 5. Part D — Storage Classes (`src/solid/repo/`)

### 5.1 `src/solid/repo/MySQLDatabaseRepository.java`
| Code | What it means in simple English |
| :--- | :--- |
| `implements IBookRepository, IMemberRepository` | Simulates one MySQL database with two tables, while letting services only see the interface they need. |
| `booksTable = new LinkedHashMap<String, Book>()` | In-memory "books table" keeping insertion order (`ISBN -> Book`). |
| `membersTable = new LinkedHashMap<String, Member>()` | In-memory "members table" keeping insertion order (`memberId -> Member`). |
| `save(Book book)` | Checks non-null, saves in `booksTable`, prints `[MySQL] Saved book: ...`. |
| `deleteByIsbn(String isbn)` | Removes the book if present, prints `[MySQL] Deleted book: ...`, returns `true` if removed or `false` otherwise. |
| `findByIsbn(String isbn)` | Returns `Optional.empty()` for `null`, else wraps lookup in `Optional.ofNullable(...)`. |
| `findAllBooks()` | Returns a read-only copy (`Collections.unmodifiableList(...)`) so outside code cannot accidentally edit the table list. |
| `save(Member)`, `findById(String)`, `findAllMembers()` | Exact same pattern for the `membersTable`. |

### 5.2 `src/solid/repo/InMemoryLoanRepository.java`
| Code | What it means in simple English |
| :--- | :--- |
| `implements ILoanRepository` | Stores loans in memory without needing a database server. |
| `loans = new LinkedHashMap<String, Loan>()` | Keeps loans in the order they were created (`loanId -> Loan`). |
| `save(Loan loan)` | Checks non-null and stores the loan by its ID. |
| `findById(String loanId)` | Safely returns `Optional<Loan>`. |
| `findAll()` | Returns an unmodifiable copy of all loans. |
| `findActiveLoans()` | Loops over all loans and returns only the ones where `!loan.isReturned()`. |
| `findByMemberId(String memberId)` | Loops over all loans and returns only the ones matching that member ID. |

---

## 6. Part E — Strategies (`src/solid/strategy/`)

Each file does **one interchangeable job** (fixes **OCP** — add new rules by adding a new file, never editing `LoanService`).

### Fine Calculators (all implement `IFineCalculator`)
- **`StandardFineCalculator.java`**:
  - `DEFAULT_DAILY_RATE = 50.0` (LKR 50/day).
  - No-arg constructor calls `this(DEFAULT_DAILY_RATE)`; custom constructor rejects negative rates.
  - `calculateFine(overdueDays)`: returns `0.0` if `overdueDays <= 0`, else `overdueDays * dailyRate`.
  - `getPolicyName()`: returns `"Standard Fine Policy (LKR 50.00/day)"`.
- **`FacultyFineCalculator.java`**:
  - Same structure, with `DEFAULT_DAILY_RATE = 20.0` (discounted academic rate).
  - `getPolicyName()`: returns `"Faculty Fine Policy (LKR 20.00/day)"`.
- **`GracePeriodFineCalculator.java`**:
  - `DEFAULT_GRACE_DAYS = 3`, `DEFAULT_DAILY_RATE = 50.0`.
  - `long chargeableDays = overdueDays - graceDays;`
  - If `chargeableDays <= 0`, returns `0.0` (still inside the free grace window).
  - Otherwise charges `chargeableDays * dailyRate` (example: 5 days late → `(5 - 3) * 50 = 100.0`).

### Notification Senders (all implement `INotificationSender`)
- **`EmailNotificationSender.java`**: Checks recipient non-null & message non-blank, then prints `[Email] To: <email> | <message>`. Channel name: `"Email"`.
- **`SMSNotificationSender.java`**: Same checks, prints `[SMS] To: <phone> | <message>`. Channel name: `"SMS"`.
- **`PushNotificationSender.java`**: Same checks, prints `[Push] Device(<memberId>) | <message>`. Channel name: `"Push"`.

---

## 7. Part F — Services (`src/solid/service/`)

Services hold the **business logic** and receive their dependencies via their **constructors** (**Constructor Dependency Injection**).

### 7.1 `src/solid/service/BookService.java`
| Code | What it means in simple English |
| :--- | :--- |
| `public BookService(IBookRepository bookRepository)` | Receives any book storage object (does not care if it is MySQL or fake memory). Rejects `null`. |
| `addBook(Book book)` | Rejects `null`. If ISBN already exists, throws `IllegalArgumentException`. Otherwise calls `bookRepository.save(book)`. |
| `removeBook(String isbn)` | Returns `false` if ISBN is blank. If the book exists and is currently borrowed (`!isAvailable()`), throws `IllegalStateException`. Otherwise deletes it. |
| `findBookByIsbn(String isbn)` / `getAllBooks()` | Simply forwards the call to `bookRepository`. |

### 7.2 `src/solid/service/MemberService.java`
| Code | What it means in simple English |
| :--- | :--- |
| `public MemberService(IMemberRepository memberRepository)` | Receives any member storage object via constructor. Rejects `null`. |
| `registerMember(Member member)` | Rejects `null`. If member ID is already registered, throws `IllegalArgumentException`. Otherwise saves the member (works for Student, Faculty, **and** Guest!). |
| `findMemberById(String memberId)` / `getAllMembers()` | Forwards lookups to `memberRepository`. |

### 7.3 `src/solid/service/LoanService.java`
| Code | What it means in simple English |
| :--- | :--- |
| 5 `private` interface fields | Holds `IBookRepository`, `IMemberRepository`, `ILoanRepository`, `IFineCalculator`, `INotificationSender` — **zero concrete classes!** |
| `private int loanSequence = 1;` | Counter to generate IDs like `LN-001`, `LN-002`, `LN-003`. |
| Constructor `LoanService(...)` | Requires all 5 interfaces (rejects any `null` using `Objects.requireNonNull`). |
| `setFineCalculator(...)` / `setNotificationSender(...)` | Lets you swap fine or notification rules while the app is running, without editing `LoanService`. |
| `getFineCalculator()` / `getNotificationSender()` | Returns the currently active strategy objects. |
| **`borrowBook(BorrowingMember member, Book book, LocalDate borrowDate)`** | Step-by-step: |
| 1. `Objects.requireNonNull(...)` | Rejects `null` inputs. |
| 2. `memberRepository.findById(...)` / `bookRepository.findByIsbn(...)` | Makes sure both the member and book are actually registered in the system. |
| 3. `if (!book.isAvailable())` | Stops if someone else already borrowed this book. |
| 4. `if (!member.canBorrow())` | Stops if the student (3/3) or faculty (10/10) hit their limit. |
| 5. `String loanId = String.format("LN-%03d", loanSequence++);` | Creates a formatted ID like `LN-001`, then increments the counter. |
| 6. `LocalDate dueDate = borrowDate.plusDays(member.getLoanDurationDays());` | Adds 14 days for students or 30 days for faculty. |
| 7. `new Loan(...)` | Builds the loan record. |
| 8. `book.markAsBorrowed(); member.incrementActiveLoans(); loanRepository.save(loan);` | Marks book unavailable, raises member loan count by 1, saves the loan. |
| 9. `notificationSender.sendNotification(member, message); return loan;` | Sends confirmation message using whatever channel is plugged in, then returns the loan. |
| **`returnBook(String loanId, LocalDate returnDate)`** | Step-by-step: |
| 1. Validate `loanId` & `returnDate` | Rejects blank ID or `null` date. |
| 2. `loanRepository.findById(...).orElseThrow(...)` | Finds the loan or throws `IllegalArgumentException` if it does not exist. |
| 3. `if (loan.isReturned())` | Blocks returning the same loan twice. |
| 4. `long overdueDays = loan.getOverdueDays(returnDate);` | Counts late days (`0` if on time). |
| 5. `double fine = fineCalculator.calculateFine(overdueDays);` | Asks the plugged-in fine strategy to calculate the fee. |
| 6. `loan.completeReturn(...); markAsReturned(); decrementActiveLoans();` | Closes the loan, puts the book back on the shelf, lowers member loan count by 1. |
| 7. `notificationSender.sendNotification(...); return loan;` | Sends receipt message and returns the updated loan. |
| `getActiveLoans()` / `getAllLoans()` | Forwards to `loanRepository`. |

---

## 8. Part G — Composition Root (`src/solid/Main.java`)

`Main.java` is the **only** place that knows about concrete classes (`MySQLDatabaseRepository`, `StandardFineCalculator`, etc.). It wires everything together and runs the demo:

1. **Create concrete repos & services (DIP):**
   - Creates `mysqlRepository` (`MySQLDatabaseRepository`) and `loanRepository` (`InMemoryLoanRepository`).
   - Passes `mysqlRepository` into `BookService` (seen only as `IBookRepository`) and `MemberService` (seen only as `IMemberRepository`).
   - Passes both repos, `loanRepository`, `StandardFineCalculator`, and `EmailNotificationSender` into `LoanService`.
2. **Add 5 books** via `bookService.addBook(...)`.
3. **Register 3 members** via `memberService.registerMember(...)`:
   - `Amaya Perera` (`StudentMember`, limit 3, 14 days).
   - `Dr. Kasun Silva` (`FacultyMember`, limit 10, 30 days).
   - `Nimal Fernando` (`GuestMember`, reading room pass `PASS-2026-09`).
   - Prints guest reading-room access to prove `GuestMember` works cleanly as a `Member` without ever throwing `UnsupportedOperationException`.
4. **Student borrowing & quota test:**
   - Borrows 3 books (`LN-001`, `LN-002`, `LN-003`).
   - Tries a 4th book inside `try/catch` — catches `IllegalStateException` and prints the expected quota rejection (`3/3`).
5. **Faculty borrowing:**
   - Borrows `Golu Hadawatha` (`LN-004`), due 30 days later (`2026-12-31`).
6. **Runtime strategy swapping (OCP — zero edits to `LoanService`):**
   - Returns `LN-001` (5 days late) with `StandardFineCalculator` + `EmailNotificationSender` → **LKR 250.00**.
   - Swaps to `GracePeriodFineCalculator` + `SMSNotificationSender`, returns `LN-002` (5 days late − 3 free = 2 days) → **LKR 100.00**.
   - Swaps to `FacultyFineCalculator` + `PushNotificationSender`, returns `LN-004` (5 days late × 20) → **LKR 100.00**.
7. **Final summary:** Prints total books (`5`), members (`3`), active loans (`1` — `LN-003`), and every loan's status.

---

## 9. Part H — Automated Test Runner (`src/test/VerificationRunner.java`)

A standalone check program (no JUnit JAR needed). It uses tiny helper methods at the bottom of the file:

- `pass(label)`: Adds `1` to `passed` and prints `[PASS] ...`.
- `assertTrue(condition, message)`: Stops with `AssertionError` if the condition is `false`.
- `assertEquals(expected, actual, message)`: Stops if two values are not equal.
- `assertDoubleEquals(expected, actual, message)`: Compares decimal numbers safely within `1e-9` tolerance.
- `assertThrows(expectedType, action, message)`: Runs a lambda; passes only if it throws the exact expected error type.
- `createContext(...)`: Builds fresh `BookService`, `MemberService`, and `LoanService` objects for each test so tests never interfere with each other.
- `seedBooks(...)`: Quickly adds dummy books (`SB-1`, `SB-2`, ...).
- `TestContext`: Small helper bundle holding the 3 services together.
- `RecordingNotifier`: A fake `INotificationSender` that saves sent messages in a `List<String>` instead of sending real emails — proves **DIP** makes testing easy!

The 6 tests it runs in `main()`:
1. `testStudentBorrowingLimitAndReturn()` — verifies student can borrow 3, 4th throws `IllegalStateException`, returning 1 allows borrowing again.
2. `testFacultyBorrowingLimit()` — verifies faculty can borrow 10 with 30-day due dates, and 11th throws `IllegalStateException`.
3. `testGuestMemberLspSafety()` — verifies `GuestMember` works as `Member`, is **not** a `BorrowingMember`, and receives notifications cleanly.
4. `testFineCalculatorStrategiesAndSwapping()` — checks exact fines for 5 late days across Standard (`250.0`), Faculty (`100.0`), and Grace Period (`100.0`), plus boundary cases (`3`, `0`, `-2` late days).
5. `testNotificationSenderStrategiesAndSwapping()` — swaps Email, SMS, Push, and `RecordingNotifier` on the same `LoanService`.
6. `testConstructorInjectionAndEdgeCases()` — checks `null` constructor arguments, unregistered book/member checkout, duplicate ISBN/member ID, deleting a borrowed book, and returning the same loan twice.
