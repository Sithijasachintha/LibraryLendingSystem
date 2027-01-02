package com.LibraryLendingSystem.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import com.LibraryLendingSystem.dto.BorrowRequest;
import com.LibraryLendingSystem.dto.LoanSummary;
import com.LibraryLendingSystem.exception.ConflictException;
import com.LibraryLendingSystem.exception.GlobalExceptionHandler;
import com.LibraryLendingSystem.model.Loan;
import com.LibraryLendingSystem.service.LoanService;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LoanController.class)
@Import(GlobalExceptionHandler.class)
class LoanControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LoanService loanService;

    @Test
    void borrowReturns201() throws Exception {
        when(loanService.borrow(any(BorrowRequest.class)))
                .thenReturn(new Loan(7L, 3L, 2L, LocalDate.of(2026, 12, 16), LocalDate.of(2027, 1, 6)));
        mockMvc.perform(post("/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"memberId\": 3, \"itemId\": 2}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.dueDate").value("2027-01-06"));
    }
    @Test
    void borrowConflictReturns409() throws Exception {
        when(loanService.borrow(any(BorrowRequest.class)))
                .thenThrow(new ConflictException("Item 1 is already on loan"));
        mockMvc.perform(post("/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"memberId\": 3, \"itemId\": 1}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Item 1 is already on loan"));
    }
    @Test
    void summaryIsNotTreatedAsLoanId() throws Exception {
        when(loanService.summary()).thenReturn(new LoanSummary(6, 3, 1, 3));
        mockMvc.perform(get("/loans/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(3))
                .andExpect(jsonPath("$.overdue").value(1));
    }
}