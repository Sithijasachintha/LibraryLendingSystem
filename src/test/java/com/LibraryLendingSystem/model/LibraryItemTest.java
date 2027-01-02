package com.LibraryLendingSystem.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LibraryItemTest {

    @Test
    void bookLoanPeriodIs21DaysThroughParentType() {
        LibraryItem item = new Book(1L, "Dune", "Frank Herbert", "978-0441172719");
        assertEquals(21, item.getLoanPeriodDays());
    }
    @Test
    void dvdLoanPeriodIs7DaysThroughParentType() {
        LibraryItem item = new DVD(2L, "Interstellar", "Christopher Nolan", 169);
        assertEquals(7, item.getLoanPeriodDays());
    }
    @Test
    void journalLoanPeriodIs3DaysThroughParentType() {
        LibraryItem item = new Journal(3L, "Nature", 612);
        assertEquals(3, item.getLoanPeriodDays());
    }
    @Test
    void newLoanIsActive() {
        Loan loan = new Loan(1L, 1L, 1L, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 22));
        assertTrue(loan.isActive());
    }
    @Test
    void activeLoanPastDueDateIsOverdue() {
        Loan loan = new Loan(1L, 1L, 1L, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 8));
        assertTrue(loan.isOverdue(LocalDate.of(2026, 12, 9)));
        assertFalse(loan.isOverdue(LocalDate.of(2026, 12, 8)));
    }
    @Test
    void returnedLoanIsNotActiveOrOverdue() {
        Loan loan = new Loan(1L, 1L, 1L, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 8));
        loan.setReturnDate(LocalDate.of(2026, 12, 20));
        assertFalse(loan.isActive());
        assertFalse(loan.isOverdue(LocalDate.of(2026, 12, 21)));
    }
}
