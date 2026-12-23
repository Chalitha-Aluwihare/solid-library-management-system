# SOLID Library Management System

**Uva Wellassa University — ICT 431-2: Object Oriented Design Patterns and Principles**

A Java group project demonstrating a step-by-step refactoring of a Library Management System from a non-SOLID "God Class" baseline (`src/bad/`) into a clean, extensible architecture (`src/solid/`) adhering to all five **SOLID** principles.

## Project Structure

```text
solid-library-management-system/
├── docs/
│   └── refactoring-walkthrough.md   # Deliverable 2 summary & per-member SOLID notes (Members 1–5)
├── src/
│   ├── bad/                         # Non-SOLID baseline (SRP, OCP, LSP, ISP, DIP violations)
│   │   ├── BadMember.java
│   │   ├── BadGuestMember.java
│   │   ├── ILibraryOperations.java
│   │   ├── LibrarySystemBad.java
│   │   └── MainBad.java
│   ├── solid/                       # Refactored SOLID architecture
│   │   ├── Main.java                # Composition root wiring constructor DI & demo flows
│   │   ├── model/                   # Book, Member, BorrowingMember, StudentMember, FacultyMember, GuestMember, Loan
│   │   ├── interfaces/              # IBookManager, IMemberManager, ILoanProcessor, IFineCalculator, INotificationSender, ILoanRepository
│   │   ├── strategy/                # Fine calculators & notification senders
│   │   ├── repo/                    # IBookRepository, IMemberRepository, MySQLDatabaseRepository, InMemoryLoanRepository
│   │   └── service/                 # BookService, MemberService, LoanService
│   └── test/
│       └── VerificationRunner.java  # Zero-dependency console test runner
├── .gitignore
└── README.md
```

## SOLID Principles at a Glance

| Principle | Baseline Problem (`src/bad/`) | Refactored Solution (`src/solid/`) |
| :--- | :--- | :--- |
| **SRP** | `LibrarySystemBad` handles books, members, loans, fines, notifications, MySQL, and reports. | Split into focused domain models (`Book`, `Member`, `Loan`) and services (`BookService`, `MemberService`, `LoanService`). |
| **OCP** | Hardcoded `if/else` fine rules and fixed email/SMS methods. | Pluggable `IFineCalculator` and `INotificationSender` strategies swappable without editing `LoanService`. |
| **LSP** | `BadGuestMember` overrides `borrowBook()` to throw `UnsupportedOperationException`. | `GuestMember` extends `Member`; only `StudentMember` and `FacultyMember` extend `BorrowingMember`. |
| **ISP** | Monolithic `ILibraryOperations` forces all clients onto 10 unrelated methods. | Segregated into `IBookManager`, `IMemberManager`, `ILoanProcessor`, `IBookRepository`, `IMemberRepository`, and `ILoanRepository`. |
| **DIP** | Business logic hardcodes MySQL persistence and notification delivery. | Services depend solely on interfaces injected through constructors in `Main`. |

## Compile & Run

From the repository root:

### 1. Non-SOLID Baseline (`bad.MainBad`)
```bash
javac -d out src/bad/*.java
java -cp out bad.MainBad
```

### 2. Refactored SOLID System (`solid.Main`)
```bash
javac -d out -sourcepath src src/solid/Main.java
java -cp out solid.Main
```

Or compile the entire project at once:
```bash
javac -d out src/bad/*.java src/solid/model/*.java src/solid/interfaces/*.java src/solid/repo/*.java src/solid/strategy/*.java src/solid/service/*.java src/solid/Main.java src/test/VerificationRunner.java
```

### 3. Verification Runner (`test.VerificationRunner`)
```bash
java -cp out test.VerificationRunner
```

> **Note:** From inside `src/`, `javac -d ../out solid/Main.java` also works cleanly with no external dependencies (standard Java 8+ APIs only).

## Documentation

- [docs/refactoring-walkthrough.md](docs/refactoring-walkthrough.md) — Deliverable 2 summary, class diagram overview, and per-member refactoring notes (Members 1–5).
- [docs/line-by-line-code-guide.md](docs/line-by-line-code-guide.md) — Simple English explanation of every Java file and how each line works.
