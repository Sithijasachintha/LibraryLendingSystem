package com.LibraryLendingSystem.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import com.LibraryLendingSystem.exception.GlobalExceptionHandler;
import com.LibraryLendingSystem.model.DVD;
import com.LibraryLendingSystem.model.LibraryItem;
import com.LibraryLendingSystem.model.LoanEvent;
import com.LibraryLendingSystem.model.LoanEventType;
import com.LibraryLendingSystem.service.LibraryItemService;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LibraryItemController.class)
@Import(GlobalExceptionHandler.class)
class LibraryItemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LibraryItemService itemService;

    @Test
    void dvdBodyWithTypeCreatesDvd() throws Exception {
        when(itemService.create(any(LibraryItem.class)))
                .thenAnswer(inv -> inv.getArgument(0));
        mockMvc.perform(post("/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\": \"DVD\", \"title\": \"Arrival\", \"director\": \"Denis Villeneuve\", \"durationMinutes\": 116}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("DVD"))
                .andExpect(jsonPath("$.loanPeriodDays").value(7));
    }
    @Test
    void itemWithoutTypeReturns400() throws Exception {
        mockMvc.perform(post("/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"No type\"}"))
                .andExpect(status().isBadRequest());
    }
    @Test
    void searchByTypeReturns200() throws Exception {
        when(itemService.search("DVD", null)).thenReturn(List.<LibraryItem>of(
                new DVD(4L, "Interstellar", "Christopher Nolan", 169)));
        mockMvc.perform(get("/items").param("type", "DVD"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Interstellar"));
    }
    @Test
    void historyReturns200() throws Exception {
        when(itemService.findHistory(2L)).thenReturn(List.of(
                new LoanEvent(1L, 2L, 4L, 3L, LoanEventType.BORROWED, LocalDate.of(2026, 11, 6))));
        mockMvc.perform(get("/items/2/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("BORROWED"));
    }
}
