# Library Management System

ICT 431-2 · Object Oriented Design Patterns and Principles
Uva Wellassa University · Group 16

## Before SOLID

[Main.java](before-solid/Main.java) runs the library scenario. [LibraryManager.java](before-solid/LibraryManager.java) contains the original design and marks each SOLID violation.

### Run

From the repository root with JDK 17 installed, run the following commands.

```sh
cd before-solid
javac *.java
java Main
```

Each run starts with five printed books, one e-book and three members. The database uses in-memory collections. Email, SMS, push messages and the e-book download are console previews.

### Lending rules

| Member | Book limit | Loan period | Daily fine |
|---|---:|---:|---:|
| Student | 3 | 14 days | LKR 50 |
| Faculty | 10 | 30 days | LKR 20 |
| Guest | 0 | Reading room only | — |

Each printed ISBN represents one copy. A borrower may reserve a copy on loan to someone else. When it comes back, the library sends a collection notice and holds it for that member. Guests can read on site. Students and faculty can download e-books.

### Demo checks

- Amaya borrows three books on 1 December. Her fourth request exceeds the student limit. Dr. Silva can still borrow that copy.
- Nimal reads *Senkottan*. His checkout attempt triggers the guest exception, which the demo catches.
- All three returns are five days late. The standard student fine is LKR 250. A three-day grace period on the second loan reduces its fine to LKR 100. The faculty fine is LKR 100.
- The December report shows four issues, two returns and LKR 350 in fines. The January report shows one return and LKR 100 in fines. *Amba Yaluwo* remains on loan.

## After SOLID

Run the same scenario from the repository root with JDK 17.

```sh
cd after-solid
javac model/*.java interfaces/*.java items/*.java strategy/*.java repo/*.java repository/*.java notification/*.java service/*.java Main.java
java Main
```

`BookService` manages catalogue entries, `MemberService` manages registration and `ReportService` prints the catalogue and reports.
`Loan` tracks dates and returns. `FinePolicies` selects a calculator for each loan.
Only a `BorrowingMember` can take out a loan.
`PrintedBook` implements `Borrowable` and `Reservable`. `EBook` implements `Downloadable`.
`LoanService` receives a `LoanRepository` and a `NotificationService` through its constructor.

## Group allocation

| Member | Name | Student ID | Section | Design problem |
|---|---|---|---|---|
| 1 | K.A.A.Lakmal | UWU/ICT/22/011 | 3.1 SRP | `LibraryManager` handles registration, checkout, fines, delivery and reporting. |
| 2 | W.N.Buddini | UWU/ICT/22/017 | 3.2 OCP | `calculateFine` branches on member type and the grace period. |
| 3 | M.S.M.Priyashan | UWU/ICT/22/019 | 3.3 LSP | `GuestMember.borrowBook` always rejects an inherited operation. |
| 4 | W.B.W.R.M.M.S.Aluwihare | UWU/ICT/22/069 | 3.4 ISP | `LibraryOperations` combines catalogue, lending, downloads, messaging and reports. |
| 5 | K.M.P.M. Bandara | UWU/ICT/22/086 | 3.5 DIP | `LibraryManager` creates `MySQLDatabase` directly and selects message channels itself. |
