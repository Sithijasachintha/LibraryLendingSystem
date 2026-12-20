# Dev Log

## 11 Dec 2026
- Did: created the Spring Boot project and package structure.
- Problem: setup errors while creating the project; fixed them.
- Decision: in-memory Map repositories, no database.

## 13 Dec 2026
- Added the LibraryItem hierarchy (abstract LibraryItem with Book, DVD and Journal, each with its own loan period)
- Added Loan and Reservation models
- All four entities now done
- Next: exceptions and error handler

## 20 Dec 2026
- Did: added the custom exceptions (400, 404, 409), `GlobalExceptionHandler`, generic `CrudStore` / `InMemoryCrudStore`, and all four in-memory repositories (`Member`, `LibraryItem`, `Loan`, `Reservation`) with realistic seed data.
- Problem: hit compile errors from a `CrudStore<T, TD>` typo, `Long` vs `long` in `Member`, and `com.example.library` imports not matching my `com.LibraryLendingSystem` package—fixed all of them and verified with `.\mvnw.cmd compile`.
- Decision: used a shared generic `InMemoryCrudStore<T>` base class and `Identifiable<Long>` interface so every repository reuses the same `Map` CRUD logic instead of duplicating code.
- Next: add `AppConfig` with the `Clock` bean, then start building the services and controllers.