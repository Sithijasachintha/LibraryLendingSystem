package com.LibraryLendingSystem.repository;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SeedDataTest {
    @Test
    void itemSeedDataHasAtLeastFiveRecords() {
        assertTrue(new InMemoryLibraryItemRepository().findAll().size() >= 5);
    }
    @Test
    void loanAndReservationSeedDataHaveAtLeastFiveRecords() {
        assertTrue(new InMemoryLoanRepository().findAll().size() >= 5);
        assertTrue(new InMemoryReservationRepository().findAll().size() >= 5);
    }
}