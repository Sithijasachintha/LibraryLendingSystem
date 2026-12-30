package com.LibraryLendingSystem.controller;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import com.LibraryLendingSystem.dto.BorrowRequest;
import com.LibraryLendingSystem.dto.LoanSummary;
import com.LibraryLendingSystem.model.Loan;
import com.LibraryLendingSystem.service.LoanService;
import java.util.List;
@RestController
@RequestMapping("/loans")
public class LoanController {
    private final LoanService loanService;
    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Borrow an item. Body: memberId and itemId")
    public Loan borrow(@RequestBody BorrowRequest request) {
        return loanService.borrow(request);
    }
    @PostMapping("/{id}/return")
    @Operation(summary = "Return the item of a loan")
    public Loan returnLoan(@PathVariable Long id) {
        return loanService.returnLoan(id);
    }
    @GetMapping
    @Operation(summary = "List loans, optionally only active (?active=true) or only returned (?active=false)")
    public List<Loan> findAll(@RequestParam(required = false) Boolean active) {
        return loanService.findAll(active);
    }
    @GetMapping("/summary")
    @Operation(summary = "Counts of total, active, overdue and returned loans")
    public LoanSummary summary() {
        return loanService.summary();
    }
    @GetMapping("/{id}")
    @Operation(summary = "Get one loan by ID")
    public Loan findById(@PathVariable Long id) {
        return loanService.findById(id);
    }
}