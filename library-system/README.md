# LibroHub Library Borrowing System
Java 21 + Spring Boot + Thymeleaf + Spring Data JPA + H2 file database (no Firebase, no database install).

## Run (VS Code, Windows)
1. Install JDK 21 and the VS Code "Extension Pack for Java" and "Spring Boot Extension Pack". Open this folder.
2. In the terminal: `mvn spring-boot:run` (or press Run on `LibraryApplication`).
3. Open http://localhost:8080 and log in.
   - Admin side (`/admin`): `admin` / `admin123` - manage books, borrowers, borrowing, returns, history.
   - User side (`/user`): `user` / `user123` - browse books, borrow for yourself, return your own books (linked to borrower BR-0001).
   Change logins in `auth/AuthService.java`.
4. Data is saved in the `data/` folder and survives restarts. Delete that folder to reset.
   **After updating to the borrower-types version, delete the `data/` folder once** (the borrowers table changed shape).
5. Port 8080 busy? Change `server.port` in `application.properties`.

## Borrower types, fines and limits
| Type | Max books | Loan days | Fine per day late |
|---|---|---|---|
| Student | 3 | 7 | PHP 5 |
| Faculty | 10 | 30 | PHP 2 |
| Guest | 1 | 3 | PHP 10 |

- The due date is set automatically from the borrower's type. Borrowing is blocked once the limit is reached.
- Late returns get a fine (days late x the type's rate), saved in the transaction and shown in Return, History, My borrowings and the admin **Overdue & fines** page.
- The borrower type is chosen at registration and cannot be changed afterwards.

## OOP map
- Encapsulation: private fields + validating setters in `Book`, `Person`, `Transaction`; `Account` password is private; `Transaction.fine` has no setter (only computed inside the class); `Borrower.canBorrow()` keeps the limit rule in one place.
- Abstraction: `BaseEntity.displayDetails()`, `Person.getRole()`, `Account.role()/canModify()`; abstract `Borrower` declares `getMaxBooks()`, `getLoanDays()`, `getFinePerDay()`.
- Inheritance: `StudentBorrower / FacultyBorrower / GuestBorrower -> Borrower -> Person -> BaseEntity`; `Book`, `Transaction -> BaseEntity`; `AdminAccount`, `UserAccount -> Account`.
- Polymorphism: `LibraryService.borrow()` and `Transaction.computeFine()` call the same borrower methods and get different answers per type; overriding `displayDetails()`, `getRole()`, `role()`, `canModify()`; overloading `Book.matches(q)` / `matches(q, cat)`.

## Photos
Background photos are loaded from Unsplash (free under the Unsplash License): Leeds Library staircase by Michael D Beckwith, bookshelf by Matthew Michael. They need internet; if offline the navy fallback colour shows. Swap them in the two `--photo-*` lines at the top of `static/css/app.css`.
