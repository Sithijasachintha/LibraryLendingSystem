package com.LibraryLendingSystem.service;

import com.LibraryLendingSystem.exception.NotFoundException;
import com.LibraryLendingSystem.model.Loan;
import com.LibraryLendingSystem.repository.LoanRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LoanService {

    private final LoanRepository loanRepository;

    public LoanService(LoanRepository loanRepository) {
        this.loanRepository = loanRepository;
    }

    public List<Loan> findAll(Boolean active) {
        return loanRepository.findAll().stream()
                .filter(loan -> active == null || loan.isActive() == active)
                .toList();
    }

    public Loan findById(Long id) {
        return loanRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Loan " + id + " not found"));
    }
}