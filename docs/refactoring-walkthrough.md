# SOLID Refactoring Walkthrough — Deliverable 2 Summary

**Course:** ICT 431-2 — Object Oriented Design Patterns and Principles  
**Institution:** Uva Wellassa University  
**System:** Library Management System (Baseline `src/bad/` → Refactored `src/solid/`)

---

## 1. Architecture Overview

The refactored system separates domain state, contracts, persistence, interchangeable algorithms, and application orchestration into five packages wired at `solid.Main`:

```mermaid
classDiagram
    class Member {
        <<abstract>>
        +getMemberId() String
        +getName() String
        +getEmail() String
        +getPhone() String
        +getMemberType()* String
    }
    class BorrowingMember {
        <<abstract>>
        +getBorrowLimit() int
        +getLoanDurationDays() int
        +canBorrow() boolean
        +incrementActiveLoans() void
        +decrementActiveLoans() void
    }
    class StudentMember
    class FacultyMember
    class GuestMember

    Member <|-- BorrowingMember
    Member <|-- GuestMember
    BorrowingMember <|-- StudentMember
    BorrowingMember <|-- FacultyMember

    class IBookManager { <<interface>> }
    class IMemberManager { <<interface>> }
    class ILoanProcessor { <<interface>> }
    class IFineCalculator { <<interface>> }
    class INotificationSender { <<interface>> }
    class ILoanRepository { <<interface>> }
    class IBookRepository { <<interface>> }
    class IMemberRepository { <<interface>> }

    class BookService
    class MemberService
    class LoanService

    class MySQLDatabaseRepository
    class InMemoryLoanRepository

    IBookManager <|.. BookService
    IMemberManager <|.. MemberService
    ILoanProcessor <|.. LoanService

    IBookRepository <|.. MySQLDatabaseRepository
    IMemberRepository <|.. MySQLDatabaseRepository
    ILoanRepository <|.. InMemoryLoanRepository

    BookService --> IBookRepository
    MemberService --> IMemberRepository
    LoanService --> IBookRepository
    LoanService --> IMemberRepository
    LoanService --> ILoanRepository
    LoanService --> IFineCalculator
    LoanService --> INotificationSender

    IFineCalculator <|.. StandardFineCalculator
    IFineCalculator <|.. FacultyFineCalculator
    IFineCalculator <|.. GracePeriodFineCalculator

    INotificationSender <|.. EmailNotificationSender
    INotificationSender <|.. SMSNotificationSender
    INotificationSender <|.. PushNotificationSender
```

---

## 2. Per-Member SOLID Refactoring Notes

### Member 1 — SRP (Single Responsibility Principle)
*Team Member: `[Insert Name / Registration No.]`*

- **Violation in `src/bad/`:** `LibrarySystemBad` is a "God Class" combining seven reasons to change: catalog CRUD, member registration, loan checkout/return, fine formulas, email/SMS messaging, MySQL persistence, and monthly reporting.
- **Refactoring in `src/solid/`:**
  - `model/`: `Book`, `Member`, `BorrowingMember`, `Loan` hold domain state and invariants only.
  - `service/BookService`: manages catalog operations only.
  - `service/MemberService`: manages member registration/lookup only.
  - `service/LoanService`: coordinates checkout/return workflows and delegates persistence, fine calculation, and notifications.
- **Benefit:** Changing a fine formula, storage engine, or notification format never touches unrelated classes.

### Member 2 — OCP (Open/Closed Principle)
*Team Member: `[Insert Name / Registration No.]`*

- **Violation in `src/bad/`:** `LibrarySystemBad.calculateFine()` relies on a hardcoded `if/else if` chain keyed by `"STUDENT"`, `"FACULTY"`, and `"GUEST"`. Supporting a new fine rule or adding Push notifications forces editing existing tested code.
- **Refactoring in `src/solid/`:**
  - Introduced `IFineCalculator` implemented by `StandardFineCalculator` (LKR 50/day), `FacultyFineCalculator` (LKR 20/day), and `GracePeriodFineCalculator` (3 free days, then LKR 50/day).
  - Introduced `INotificationSender` implemented by `EmailNotificationSender`, `SMSNotificationSender`, and `PushNotificationSender`.
- **Benefit:** New policies or channels are added as new classes (extension) without modifying `LoanService` (closed for modification).

### Member 3 — LSP (Liskov Substitution Principle)
*Team Member: `[Insert Name / Registration No.]`*

- **Violation in `src/bad/`:** `BadGuestMember` inherits `borrowBook()` from `BadMember` and overrides it to throw `UnsupportedOperationException`, breaking any caller expecting a substitutable `BadMember`.
- **Refactoring in `src/solid/`:**
  - `Member` holds only shared identity and contact details (no borrowing methods).
  - `BorrowingMember extends Member` introduces borrowing quotas, loan durations, and active-loan tracking.
  - `StudentMember` (limit `3`, `14` days) and `FacultyMember` (limit `10`, `30` days) extend `BorrowingMember`.
  - `GuestMember` extends `Member` directly with reading-room access (`accessPassId`, `canAccessReadingRoom()`).
  - `ILoanProcessor.borrowBook(BorrowingMember, Book, LocalDate)` rejects `GuestMember` at compile time — zero runtime crashes, zero `instanceof` checks.
- **Benefit:** Every subtype safely replaces its parent contract everywhere it is accepted.

### Member 4 — ISP (Interface Segregation Principle)
*Team Member: `[Insert Name / Registration No.]`*

- **Violation in `src/bad/`:** `ILibraryOperations` bundles 10 unrelated methods (catalog, members, loans, fines, email, SMS, MySQL, reports) into one fat interface.
- **Refactoring in `src/solid/`:**
  - Service interfaces: `IBookManager`, `IMemberManager`, `ILoanProcessor`.
  - Strategy interfaces: `IFineCalculator`, `INotificationSender`.
  - Repository interfaces: `IBookRepository`, `IMemberRepository`, `ILoanRepository`.
- **Benefit:** Even though `MySQLDatabaseRepository` implements both `IBookRepository` and `IMemberRepository`, `BookService` sees only `IBookRepository` and `MemberService` sees only `IMemberRepository`.

### Member 5 — DIP (Dependency Inversion Principle)
*Team Member: `[Insert Name / Registration No.]`*

- **Violation in `src/bad/`:** `LibrarySystemBad` embeds `saveToMySQLDatabase()`, `sendEmailNotification()`, and `sendSMSNotification()` directly inside business logic, making unit testing and backend replacement impossible without rewriting the class.
- **Refactoring in `src/solid/`:**
  - High-level services depend purely on abstractions (`IBookRepository`, `IMemberRepository`, `ILoanRepository`, `IFineCalculator`, `INotificationSender`).
  - Concrete implementations (`MySQLDatabaseRepository`, `InMemoryLoanRepository`, concrete strategies) are instantiated once in `solid.Main` and passed via **constructor dependency injection**.
- **Benefit:** Replacing MySQL with PostgreSQL or injecting a fake `INotificationSender` in `test.VerificationRunner` requires zero changes to any service class.

---

## 3. Verification Summary

`src/test/VerificationRunner.java` checks:
1. `StudentMember` quota enforcement (3 concurrent loans max; returning frees a slot).
2. `FacultyMember` quota enforcement (10 concurrent loans max; 30-day due dates).
3. `GuestMember` LSP safety (`Member` substitutable, excluded from `BorrowingMember`, notifications succeed without exceptions).
4. `IFineCalculator` swapping (`StandardFineCalculator`, `FacultyFineCalculator`, `GracePeriodFineCalculator`) and boundary dates.
5. `INotificationSender` swapping (`EmailNotificationSender`, `SMSNotificationSender`, `PushNotificationSender`) plus a custom test-double implementation.
6. Constructor DI null validation, duplicate ISBN/member ID rejection, unregistered entity rejection, borrowed-book removal guard, and double-return guard.

---

## 4. Known Design Trade-offs & Viva Discussion Points

1. **Interface package placement:** `ILoanRepository` lives in `solid.interfaces` while `IBookRepository` and `IMemberRepository` live in `solid.repo` to preserve the Deliverable 2 package layout. In a larger production codebase, grouping all repository interfaces together under `repo` (or all ports under `interfaces`) would improve consistency.
2. **Duplicate active-loan state:** `BorrowingMember.activeLoanCount` caches the member's count alongside `ILoanRepository`. A single source of truth (`loanRepository.findActiveLoans()` filtered by member) eliminates any risk of counter drift if a loan is modified directly.
3. **Mutable vs. immutable strategies on `LoanService`:** Providing `setFineCalculator()` / `setNotificationSender()` showcases runtime Strategy swapping, while making those fields `final` (constructor-only) guarantees thread safety and stronger immutability.
4. **Simulated persistence & loan IDs:** `MySQLDatabaseRepository` simulates database tables with `LinkedHashMap` so the project runs without a JDBC server, and `loanSequence` is an in-memory counter (a real DB would use auto-increment keys or UUIDs).
5. **Per-member automatic fine policy selection:** Currently `LoanService` applies whichever `IFineCalculator` is injected (classic Strategy pattern). If students and faculty must automatically use different rates on the same `LoanService` instance, a policy resolver/factory (`Map<Class<? extends BorrowingMember>, IFineCalculator>`) can be injected without breaking OCP.
6. **Concurrent checkout & return atomicity:** Neither `MySQLDatabaseRepository` nor `InMemoryLoanRepository` is synchronized; multi-threaded access would require thread-safe collections and locking/transactions.
7. **Name clash avoided via type erasure:** Because `MySQLDatabaseRepository` implements both `IBookRepository` and `IMemberRepository`, their list-all methods are named `findAllBooks()` and `findAllMembers()` rather than both being `findAll()`, preventing a Java return-type clash after generic erasure.
