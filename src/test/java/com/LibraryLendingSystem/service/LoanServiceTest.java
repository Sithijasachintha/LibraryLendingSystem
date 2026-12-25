package com.LibraryLendingSystem.service;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.LibraryLendingSystem.dto.BorrowRequest;
import com.LibraryLendingSystem.exception.BadRequestException;
import com.LibraryLendingSystem.exception.NotFoundException;
import com.LibraryLendingSystem.model.Book;
import com.LibraryLendingSystem.model.DVD;
import com.LibraryLendingSystem.model.Loan;
import com.LibraryLendingSystem.model.Member;
import com.LibraryLendingSystem.model.MembershipTier;
import com.LibraryLendingSystem.repository.LibraryItemRepository;
import com.LibraryLendingSystem.repository.LoanRepository;
import com.LibraryLendingSystem.repository.MemberRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertEquals;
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
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-16T10:00:00Z"), ZoneOffset.UTC);
    private LoanService service;
    private final Member standardMember = new Member(1L, "Nimal", "nimal@example.com", MembershipTier.STANDARD);
    @BeforeEach
    void setUp() {
        service = new LoanService(loanRepository, memberRepository, itemRepository, clock);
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
        Loan loan = service.borrow(new BorrowRequest(1L, 2L));
        assertEquals(TODAY, loan.getBorrowDate());
        assertEquals(TODAY.plusDays(21), loan.getDueDate());
    }
    @Test
    void borrowDvdSetsDueDate7DaysLater() {
        saveReturnsItsArgument();
        when(memberRepository.findById(1L)).thenReturn(Optional.of(standardMember));
        when(itemRepository.findById(5L)).thenReturn(Optional.of(new DVD(5L, "Spirited Away", "Hayao Miyazaki", 125)));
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
        assertThrows(NotFoundException.class, ()-> service.borrow(new BorrowRequest(99L, 2L)));
    }

    @Test
    void borrowUnknownItemIsNotFound() {
        when(memberRepository.findById(1L)).thenReturn(Optional.of(standardMember));
        when(itemRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.borrow(new BorrowRequest(1L, 99L)));
    }
}