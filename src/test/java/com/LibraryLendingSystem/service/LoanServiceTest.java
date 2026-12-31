package com.LibraryLendingSystem.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.LibraryLendingSystem.dto.BorrowRequest;
import com.LibraryLendingSystem.dto.LoanSummary;
import com.LibraryLendingSystem.exception.BadRequestException;
import com.LibraryLendingSystem.exception.ConflictException;
import com.LibraryLendingSystem.exception.NotFoundException;
import com.LibraryLendingSystem.model.Book;
import com.LibraryLendingSystem.model.DVD;
import com.LibraryLendingSystem.model.Loan;
import com.LibraryLendingSystem.model.LoanEvent;
import com.LibraryLendingSystem.model.Member;
import com.LibraryLendingSystem.model.MembershipTier;
import com.LibraryLendingSystem.repository.LibraryItemRepository;
import com.LibraryLendingSystem.repository.LoanEventRepository;
import com.LibraryLendingSystem.repository.LoanRepository;
import com.LibraryLendingSystem.repository.MemberRepository;
import com.LibraryLendingSystem.service.limit.LoanLimitRule;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 16);
    @Mock private LoanRepository loanRepository;
    @Mock private MemberRepository memberRepository;
    @Mock private LibraryItemRepository itemRepository;
    @Mock private LoanEventRepository loanEventRepository;
    @Mock private LoanLimitRule loanLimitRule;
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-16T10:00:00Z"), ZoneOffset.UTC);
    private LoanService service;
    private final Member standardMember = new Member(1L, "Nimal", "nimal@example.com", MembershipTier.STANDARD);
    @BeforeEach
    void setUp() {
        service = new LoanService(loanRepository, memberRepository, itemRepository,
                loanEventRepository, loanLimitRule, clock);
    }
    private void saveReturnsItsArgument() {
        when(loanRepository.save(any(Loan.class))).thenAnswer(inv -> {
            Loan loan = inv.getArgument(0);
            loan.setId(10L);
            return loan;
        });
    }
    @Test
    void borrowBookSetsDueDate21DaysLater() {
        saveReturnsItsArgument();
        when(memberRepository.findById(1L)).thenReturn(Optional.of(standardMember));
        when(itemRepository.findById(2L)).thenReturn(Optional.of(new Book(2L, "Clean Code", "Robert C. Martin", "x")));
        when(loanRepository.findActiveByItemId(2L)).thenReturn(Optional.empty());
        when(loanRepository.findByMemberId(1L)).thenReturn(List.of());
        when(loanLimitRule.maxActiveLoans(MembershipTier.STANDARD)).thenReturn(3);
        Loan loan = service.borrow(new BorrowRequest(1L, 2L));
        assertEquals(TODAY, loan.getBorrowDate());
        assertEquals(TODAY.plusDays(21), loan.getDueDate());
        verify(loanEventRepository).save(any(LoanEvent.class));
    }
    @Test
    void borrowDvdSetsDueDate7DaysLater() {
        saveReturnsItsArgument();
        when(memberRepository.findById(1L)).thenReturn(Optional.of(standardMember));
        when(itemRepository.findById(5L)).thenReturn(Optional.of(new DVD(5L, "Spirited Away", "Hayao Miyazaki", 125)));
        when(loanRepository.findActiveByItemId(5L)).thenReturn(Optional.empty());
        when(loanRepository.findByMemberId(1L)).thenReturn(List.of());
        when(loanLimitRule.maxActiveLoans(MembershipTier.STANDARD)).thenReturn(3);
        Loan loan = service.borrow(new BorrowRequest(1L, 5L));
        assertEquals(TODAY.plusDays(7), loan.getDueDate());
    }
    @Test
    void borrowMissingMemberIdIsBadRequest() {
        assertThrows(BadRequestException.class, () -> service.borrow(new BorrowRequest(null, 2L)));
        verify(loanRepository, never()).save(any());
    }
    @Test
    void borrowMissingItemIdIsBadRequest() {
        assertThrows(BadRequestException.class, () -> service.borrow(new BorrowRequest(1L, null)));
    }
    @Test
    void borrowUnknownMemberIsNotFound() {
        when(memberRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.borrow(new BorrowRequest(99L, 2L)));
    }
    @Test
    void borrowUnknownItemIsNotFound() {
        when(memberRepository.findById(1L)).thenReturn(Optional.of(standardMember));
        when(itemRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.borrow(new BorrowRequest(1L, 99L)));
    }
    @Test
    void borrowItemAlreadyOnLoanIsConflict() {
        when(memberRepository.findById(1L)).thenReturn(Optional.of(standardMember));
        when(itemRepository.findById(2L)).thenReturn(Optional.of(new Book(2L, "Clean Code", "a", "x")));
        when(loanRepository.findActiveByItemId(2L))
                .thenReturn(Optional.of(new Loan(1L, 3L, 2L, TODAY.minusDays(1), TODAY.plusDays(20))));
        assertThrows(ConflictException.class, () -> service.borrow(new BorrowRequest(1L, 2L)));
        verify(loanRepository, never()).save(any());
    }
    @Test
    void borrowWithOverdueLoanIsConflict() {
        when(memberRepository.findById(1L)).thenReturn(Optional.of(standardMember));
        when(itemRepository.findById(2L)).thenReturn(Optional.of(new Book(2L, "Clean Code", "a", "x")));
        when(loanRepository.findActiveByItemId(2L)).thenReturn(Optional.empty());
        Loan overdue = new Loan(5L, 1L, 6L, TODAY.minusDays(10), TODAY.minusDays(3));
        when(loanRepository.findByMemberId(1L)).thenReturn(List.of(overdue));
        assertThrows(ConflictException.class, () -> service.borrow(new BorrowRequest(1L, 2L)));
        verify(loanRepository, never()).save(any());
    }
    @Test
    void borrowAtTierLimitIsConflict() {
        when(memberRepository.findById(1L)).thenReturn(Optional.of(standardMember));
        when(itemRepository.findById(2L)).thenReturn(Optional.of(new Book(2L, "Clean Code", "a", "x")));
        when(loanRepository.findActiveByItemId(2L)).thenReturn(Optional.empty());
        when(loanRepository.findByMemberId(1L)).thenReturn(List.of(
                new Loan(1L, 1L, 3L, TODAY.minusDays(1), TODAY.plusDays(20)),
                new Loan(2L, 1L, 4L, TODAY.minusDays(1), TODAY.plusDays(6)),
                new Loan(3L, 1L, 5L, TODAY.minusDays(1), TODAY.plusDays(6))));
        when(loanLimitRule.maxActiveLoans(MembershipTier.STANDARD)).thenReturn(3);
        assertThrows(ConflictException.class, () -> service.borrow(new BorrowRequest(1L, 2L)));
        verify(loanRepository, never()).save(any());
    }
    @Test
    void returnedLoansDoNotCountTowardsTierLimit() {
        saveReturnsItsArgument();
        when(memberRepository.findById(1L)).thenReturn(Optional.of(standardMember));
        when(itemRepository.findById(2L)).thenReturn(Optional.of(new Book(2L, "Clean Code", "a", "x")));
        when(loanRepository.findActiveByItemId(2L)).thenReturn(Optional.empty());
        Loan returned1 = new Loan(1L, 1L, 3L, TODAY.minusDays(30), TODAY.minusDays(9));
        returned1.setReturnDate(TODAY.minusDays(10));
        Loan returned2 = new Loan(2L, 1L, 4L, TODAY.minusDays(30), TODAY.minusDays(23));
        returned2.setReturnDate(TODAY.minusDays(20));
        Loan active = new Loan(3L, 1L, 5L, TODAY.minusDays(1), TODAY.plusDays(6));
        when(loanRepository.findByMemberId(1L)).thenReturn(List.of(returned1, returned2, active));
        when(loanLimitRule.maxActiveLoans(MembershipTier.STANDARD)).thenReturn(3);
        Loan loan = service.borrow(new BorrowRequest(1L, 2L));
        assertEquals(2L, loan.getItemId());
    }
    @Test
    void returnSetsReturnDateToToday() {
        Loan loan = new Loan(1L, 1L, 1L, TODAY.minusDays(5), TODAY.plusDays(16));
        when(loanRepository.findById(1L)).thenReturn(Optional.of(loan));
        when(loanRepository.save(loan)).thenReturn(loan);
        Loan result = service.returnLoan(1L);
        assertEquals(TODAY, result.getReturnDate());
        assertFalse(result.isActive());
    }
    @Test
    void returnAlreadyReturnedLoanIsConflict() {
        Loan loan = new Loan(4L, 3L, 2L, TODAY.minusDays(40), TODAY.minusDays(19));
        loan.setReturnDate(TODAY.minusDays(20));
        when(loanRepository.findById(4L)).thenReturn(Optional.of(loan));
        assertThrows(ConflictException.class, () -> service.returnLoan(4L));
    }
    @Test
    void returnUnknownLoanIsNotFound() {
        when(loanRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.returnLoan(99L));
    }
    @Test
    void summaryCountsActiveOverdueAndReturned() {
        Loan returned = new Loan(3L, 3L, 2L, TODAY.minusDays(40), TODAY.minusDays(19));
        returned.setReturnDate(TODAY.minusDays(20));
        when(loanRepository.findAll()).thenReturn(List.of(
                new Loan(1L, 1L, 1L, TODAY.minusDays(5), TODAY.plusDays(16)),
                new Loan(2L, 4L, 6L, TODAY.minusDays(10), TODAY.minusDays(7)),
                returned));
        LoanSummary summary = service.summary();
        assertEquals(3, summary.getTotal());
        assertEquals(2, summary.getActive());
        assertEquals(1, summary.getOverdue());
        assertEquals(1, summary.getReturned());
    }
}