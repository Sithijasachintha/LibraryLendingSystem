package com.LibraryLendingSystem.controller;

import com.LibraryLendingSystem.model.Loan;
import com.LibraryLendingSystem.service.LoanService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @GetMapping
    @Operation(summary = "List loans, optionally only active (?active=true) or only returned (?active=false)")
    public List<Loan> findAll(@RequestParam(required = false) Boolean active) {
        return loanService.findAll(active);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one loan by ID")
    public Loan findById(@PathVariable Long id) {
        return loanService.findById(id);
    }
}