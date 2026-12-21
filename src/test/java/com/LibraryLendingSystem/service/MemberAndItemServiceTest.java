package com.LibraryLendingSystem.service;

import com.LibraryLendingSystem.exception.BadRequestException;
import com.LibraryLendingSystem.exception.NotFoundException;
import com.LibraryLendingSystem.model.Member;
import com.LibraryLendingSystem.model.MembershipTier;
import com.LibraryLendingSystem.repository.InMemoryMemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MemberAndItemServiceTest {

    private MemberService memberService;

    @BeforeEach
    void setUp() {
        memberService = new MemberService(new InMemoryMemberRepository());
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
}