package com.LibraryLendingSystem.service;

import org.springframework.stereotype.Service;
import com.LibraryLendingSystem.dto.BorrowRequest;
import com.LibraryLendingSystem.dto.LoanSummary;
import com.LibraryLendingSystem.exception.BadRequestException;
import com.LibraryLendingSystem.exception.ConflictException;
import com.LibraryLendingSystem.exception.NotFoundException;
import com.LibraryLendingSystem.model.LibraryItem;
import com.LibraryLendingSystem.model.LoanEvent;
import com.LibraryLendingSystem.model.LoanEventType;
import com.LibraryLendingSystem.model.Member;
import com.LibraryLendingSystem.model.Loan;
import com.LibraryLendingSystem.repository.LibraryItemRepository;
import com.LibraryLendingSystem.repository.LoanEventRepository;
import com.LibraryLendingSystem.repository.LoanRepository;
import com.LibraryLendingSystem.repository.MemberRepository;
import com.LibraryLendingSystem.service.limit.LoanLimitRule;

import java.time.Clock;
import java.time.LocalDate;

import java.util.List;

@Service
public class LoanService {
    private final LoanRepository loanRepository;
    private final MemberRepository memberRepository;
    private final LibraryItemRepository itemRepository;
    private final LoanEventRepository loanEventRepository;
    private final LoanLimitRule loanLimitRule;
    private final Clock clock;

    public LoanService(LoanRepository loanRepository,
                       MemberRepository memberRepository,
                       LibraryItemRepository itemRepository,
                       LoanEventRepository loanEventRepository,
                       LoanLimitRule loanLimitRule,
                       Clock clock) {
        this.loanRepository = loanRepository;
        this.memberRepository = memberRepository;
        this.itemRepository = itemRepository;
        this.loanEventRepository = loanEventRepository;
        this.loanLimitRule = loanLimitRule;
        this.clock = clock;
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
    public Loan borrow(BorrowRequest request) {
        if (request == null || request.getMemberId() == null) {
            throw new BadRequestException("memberId is required");
        }
        if (request.getItemId() == null) {
            throw new BadRequestException("itemId is required");
        }
        Member member = memberRepository.findById(request.getMemberId())
                .orElseThrow(() -> new NotFoundException("Member " + request.getMemberId() + " not found"));
        LibraryItem item = itemRepository.findById(request.getItemId())
                .orElseThrow(() -> new NotFoundException("Item " + request.getItemId() + " not found"));
        if (loanRepository.findActiveByItemId(item.getId()).isPresent()) {
            throw new ConflictException("Item " + item.getId() + " is already on loan");
        }
        checkNoOverdueLoan(member);
        checkTierLimit(member);
        //    subclass version of getLoanPeriodDays()
        LocalDate today = LocalDate.now(clock);
        LocalDate dueDate = today.plusDays(item.getLoanPeriodDays());
        Loan loan = loanRepository.save(new Loan(null, member.getId(), item.getId(), today, dueDate));
        recordEvent(loan, LoanEventType.BORROWED, today);
        return loan;
    }
    public Loan returnLoan(Long id) {
        Loan loan = findById(id);
        if (!loan.isActive()) {
            throw new ConflictException("Loan " + id + " was already returned on " + loan.getReturnDate());
        }
        LocalDate today = LocalDate.now(clock);
        loan.setReturnDate(today);
        loanRepository.save(loan);
        recordEvent(loan, LoanEventType.RETURNED, today);
        return loan;
    }
    public LoanSummary summary() {
        List<Loan> loans = loanRepository.findAll();
        LocalDate today = LocalDate.now(clock);
        long active = loans.stream().filter(Loan::isActive).count();
        long overdue = loans.stream().filter(loan -> loan.isOverdue(today)).count();
        long returned = loans.stream().filter(loan -> !loan.isActive()).count();
        return new LoanSummary(loans.size(), active, overdue, returned);
    }
    private void checkNoOverdueLoan(Member member) {
        LocalDate today = LocalDate.now(clock);
        boolean hasOverdue = loanRepository.findByMemberId(member.getId()).stream()
                .anyMatch(loan -> loan.isOverdue(today));
        if (hasOverdue) {
            throw new ConflictException("Member " + member.getId() + " has an overdue loan");
        }
    }
    private void checkTierLimit(Member member) {
        List<Loan> memberLoans = loanRepository.findByMemberId(member.getId());
        long activeLoans = memberLoans.stream()
                .filter(Loan::isActive)
                .count();
        int limit = loanLimitRule.maxActiveLoans(member.getTier());
        if (activeLoans >= limit) {
            throw new ConflictException("Member " + member.getId()
                    + " has reached the " + member.getTier()
                    + " limit of " + limit + " active loans");
        }
    }
    private void recordEvent(Loan loan, LoanEventType type, LocalDate date) {
        loanEventRepository.save(new LoanEvent(null, loan.getItemId(), loan.getId(), loan.getMemberId(), type, date));
    }
}

