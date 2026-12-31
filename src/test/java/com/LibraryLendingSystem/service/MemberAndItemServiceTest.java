package com.LibraryLendingSystem.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.LibraryLendingSystem.exception.BadRequestException;
import com.LibraryLendingSystem.exception.NotFoundException;
import com.LibraryLendingSystem.model.Book;
import com.LibraryLendingSystem.model.LibraryItem;
import com.LibraryLendingSystem.model.LoanEvent;
import com.LibraryLendingSystem.model.Member;
import com.LibraryLendingSystem.model.MembershipTier;
import com.LibraryLendingSystem.repository.InMemoryLibraryItemRepository;
import com.LibraryLendingSystem.repository.InMemoryLoanEventRepository;
import com.LibraryLendingSystem.repository.InMemoryLoanRepository;
import com.LibraryLendingSystem.repository.InMemoryMemberRepository;
import com.LibraryLendingSystem.repository.InMemoryReservationRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MemberAndItemServiceTest {
    private MemberService memberService;
    private LibraryItemService itemService;

    @BeforeEach
    void setUp() {
        memberService = new MemberService(new InMemoryMemberRepository(),
                new InMemoryLoanRepository(), new InMemoryReservationRepository());
        InMemoryLoanRepository loans = new InMemoryLoanRepository();
        itemService = new LibraryItemService(new InMemoryLibraryItemRepository(), new InMemoryLoanEventRepository(loans));
    }
    @Test
    void unknownMemberIsNotFound() {
        assertThrows(NotFoundException.class, () -> memberService.findById(999L));
    }
    @Test
    void blankMemberNameIsBadRequest() {
        assertThrows(BadRequestException.class,
                () -> memberService.create(new Member(null, "  ", "a@example.com", MembershipTier.STUDENT)));
    }
    @Test
    void missingTierIsBadRequest() {
        assertThrows(BadRequestException.class,
                () -> memberService.create(new Member(null, "Ann", "ann@example.com", null)));
    }
    @Test
    void createMemberGivesNewId() {
        Member created = memberService.create(new Member(null, "Ann", "ann@example.com", MembershipTier.STUDENT));
        assertEquals(7L, created.getId());
    }
    @Test
    void searchByTypeReturnsOnlyThatType() {
        List<LibraryItem> books = itemService.search("book", null);
        assertEquals(3, books.size());
        assertTrue(books.stream().allMatch(i -> i instanceof Book));
    }
    @Test
    void searchByTitleIsCaseInsensitive() {
        List<LibraryItem> found = itemService.search(null, "DUNE");
        assertEquals(1, found.size());
        assertEquals("Dune", found.get(0).getTitle());
    }
    @Test
    void unknownSearchTypeIsBadRequest() {
        assertThrows(BadRequestException.class, () -> itemService.search("MAGAZINE", null));
    }
    @Test
    void blankItemTitleIsBadRequest() {
        assertThrows(BadRequestException.class, () -> itemService.create(new Book(null, "", "a", "x")));
    }
    @Test
    void historyOfReturnedItemHasBorrowAndReturn() {
        List<LoanEvent> history = itemService.findHistory(2L);
        assertEquals(4, history.size());   // loans 4 and 6, each borrowed and returned
    }
    @Test
    void historyOfUnknownItemIsNotFound() {
        assertThrows(NotFoundException.class, () -> itemService.findHistory(999L));
    }
    @Test
    void memberLoansAreFound() {
        assertEquals(2, memberService.findLoans(1L).size());
    }
}