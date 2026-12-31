package com.LibraryLendingSystem.repository;

import org.springframework.stereotype.Repository;
import com.LibraryLendingSystem.model.Loan;
import com.LibraryLendingSystem.model.LoanEvent;
import com.LibraryLendingSystem.model.LoanEventType;

import java.util.List;

@Repository
public class InMemoryLoanEventRepository extends InMemoryCrudStore<LoanEvent> implements LoanEventRepository {
    public InMemoryLoanEventRepository(LoanRepository loanRepository) {
        for (Loan loan : loanRepository.findAll()) {
            save(new LoanEvent(null, loan.getItemId(), loan.getId(), loan.getMemberId(),
                    LoanEventType.BORROWED, loan.getBorrowDate()));
            if (!loan.isActive()) {
                save(new LoanEvent(null, loan.getItemId(), loan.getId(), loan.getMemberId(),
                        LoanEventType.RETURNED, loan.getReturnDate()));
            }
        }
    }
    @Override
    public List<LoanEvent> findByItemId(Long itemId) {
        return store.values().stream()
                .filter(e -> e.getItemId().equals(itemId))
                .toList();
    }
}