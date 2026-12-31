package com.LibraryLendingSystem.controller;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import com.LibraryLendingSystem.model.LibraryItem;
import com.LibraryLendingSystem.model.LoanEvent;
import com.LibraryLendingSystem.service.LibraryItemService;

import java.util.List;

@RestController
@RequestMapping("/items")
public class LibraryItemController {
    private final LibraryItemService itemService;

    public LibraryItemController(LibraryItemService itemService) {
        this.itemService = itemService;
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create an item. The body must include \"type\": BOOK, DVD or JOURNAL")
    public LibraryItem create(@RequestBody LibraryItem item) {
        return itemService.create(item);
    }
    @GetMapping
    @Operation(summary = "List items, optionally filtered by type (BOOK, DVD, JOURNAL) and/or part of the title")
    public List<LibraryItem> search(@RequestParam(required = false) String type,
                                    @RequestParam(required = false) String title) {
        return itemService.search(type, title);
    }
    @GetMapping("/{id}")
    @Operation(summary = "Get one item by ID")
    public LibraryItem findById(@PathVariable Long id) {
        return itemService.findById(id);
    }
    @PutMapping("/{id}")
    @Operation(summary = "Update an item. The type must stay the same")
    public LibraryItem update(@PathVariable Long id, @RequestBody LibraryItem item) {
        return itemService.update(id, item);
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete an item")
    public void delete(@PathVariable Long id) {
        itemService.delete(id);
    }
    @GetMapping("/{id}/history")
    @Operation(summary = "Extension: loan history of one item (borrowed and returned events)")
    public List<LoanEvent> history(@PathVariable Long id) {
        return itemService.findHistory(id);
    }
}