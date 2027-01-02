package com.LibraryLendingSystem.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import com.LibraryLendingSystem.exception.BadRequestException;
import com.LibraryLendingSystem.exception.GlobalExceptionHandler;
import com.LibraryLendingSystem.exception.NotFoundException;
import com.LibraryLendingSystem.model.Member;
import com.LibraryLendingSystem.model.MembershipTier;
import com.LibraryLendingSystem.service.MemberService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MemberController.class)
@Import(GlobalExceptionHandler.class)
class MemberControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MemberService memberService;

    @Test
    void listMembersReturns200() throws Exception {
        when(memberService.findAll()).thenReturn(List.of(
                new Member(1L, "Nimal", "nimal@example.com", MembershipTier.STANDARD)));
        mockMvc.perform(get("/members"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Nimal"));
    }
    @Test
    void unknownMemberReturns404WithMessage() throws Exception {
        when(memberService.findById(999L)).thenThrow(new NotFoundException("Member 999 not found"));
        mockMvc.perform(get("/members/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Member 999 not found"));
    }
    @Test
    void createMemberReturns201() throws Exception {
        when(memberService.create(any(Member.class)))
                .thenReturn(new Member(7L, "Ann", "ann@example.com", MembershipTier.STUDENT));
        mockMvc.perform(post("/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Ann\", \"email\": \"ann@example.com\", \"tier\": \"STUDENT\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(7));
    }
    @Test
    void blankNameReturns400() throws Exception {
        when(memberService.create(any(Member.class)))
                .thenThrow(new BadRequestException("Member name must not be blank"));
        mockMvc.perform(post("/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"\", \"email\": \"ann@example.com\", \"tier\": \"STUDENT\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Member name must not be blank"));
    }
}