package com.LibraryLendingSystem.repository;

import com.LibraryLendingSystem.model.Loan;

import java.util.List;
import java.util.Optional;

public interface LoanRepository extends CrudStore<Loan, Long> {

    List<Loan> findByMemberId(Long memberId);

    Optional<Loan> findActiveByItemId(Long itemId);

    List<Loan> findByItemId(Long itemId);
}