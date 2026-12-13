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