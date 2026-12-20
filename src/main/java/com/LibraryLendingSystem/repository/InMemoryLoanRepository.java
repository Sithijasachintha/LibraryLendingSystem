package com.LibraryLendingSystem.repository;

import com.LibraryLendingSystem.model.Loan;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class InMemoryLoanRepository extends InMemoryCrudStore<Loan> implements LoanRepository {

    // Dates are relative to today, so the overdue loan stays overdue whenever the app is started.
    public InMemoryLoanRepository() {
        LocalDate today = LocalDate.now();

        save(new Loan(null, 1L, 1L, today.minusDays(5), today.plusDays(16)));
        save(new Loan(null, 2L, 4L, today.minusDays(2), today.plusDays(5)));
        Loan overdue = new Loan(null, 4L, 6L, today.minusDays(10), today.minusDays(7));
        save(overdue);
        save(returned(new Loan(null, 3L, 2L, today.minusDays(40), today.minusDays(19)), today.minusDays(20)));
        save(returned(new Loan(null, 5L, 3L, today.minusDays(30), today.minusDays(9)), today.minusDays(12)));
        save(returned(new Loan(null, 1L, 2L, today.minusDays(25), today.minusDays(4)), today.minusDays(6)));
    }

    private Loan returned(Loan loan, LocalDate returnDate) {
        loan.setReturnDate(returnDate);
        return loan;
    }

    @Override
    public List<Loan> findByMemberId(Long memberId) {
        return store.values().stream()
                .filter(loan -> loan.getMemberId().equals(memberId))
                .toList();
    }

    @Override
    public Optional<Loan> findActiveByItemId(Long itemId) {
        return store.values().stream()
                .filter(Loan::isActive)
                .filter(loan -> loan.getItemId().equals(itemId))
                .findFirst();
    }

    @Override
    public List<Loan> findByItemId(Long itemId) {
        return store.values().stream()
                .filter(loan -> loan.getItemId().equals(itemId))
                .toList();
    }
}