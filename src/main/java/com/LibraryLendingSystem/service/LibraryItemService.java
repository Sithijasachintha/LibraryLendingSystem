package com.LibraryLendingSystem.service;

import org.springframework.stereotype.Service;
import com.LibraryLendingSystem.exception.BadRequestException;
import com.LibraryLendingSystem.exception.NotFoundException;
import com.LibraryLendingSystem.model.Book;
import com.LibraryLendingSystem.model.DVD;
import com.LibraryLendingSystem.model.Journal;
import com.LibraryLendingSystem.model.LibraryItem;
import com.LibraryLendingSystem.model.LoanEvent;
import com.LibraryLendingSystem.repository.LibraryItemRepository;
import com.LibraryLendingSystem.repository.LoanEventRepository;

import java.util.List;
import java.util.Locale;

@Service
public class LibraryItemService {
    private final LibraryItemRepository itemRepository;
    private final LoanEventRepository loanEventRepository;
    public LibraryItemService(LibraryItemRepository itemRepository, LoanEventRepository loanEventRepository) {
        this.itemRepository = itemRepository;
        this.loanEventRepository = loanEventRepository;
    }
    public List<LibraryItem> findAll() {
        return itemRepository.findAll();
    }
    public List<LibraryItem> search(String type, String title) {
        Class<?> wantedClass = type == null || type.isBlank() ? null : classForType(type);
        String wantedTitle = title == null ? "" : title.trim().toLowerCase(Locale.ROOT);
        return itemRepository.findAll().stream()
                .filter(item -> wantedClass == null || wantedClass.isInstance(item))
                .filter(item -> item.getTitle() != null
                        && item.getTitle().toLowerCase(Locale.ROOT).contains(wantedTitle))
                .toList();
    }
    private Class<?> classForType(String type) {
        return switch (type.trim().toUpperCase(Locale.ROOT)) {
            case "BOOK" -> Book.class;
            case "DVD" -> DVD.class;
            case "JOURNAL" -> Journal.class;
            default -> throw new BadRequestException("Unknown item type '" + type + "'. Use BOOK, DVD or JOURNAL");
        };
    }
    public LibraryItem findById(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Item " + id + " not found"));
    }
    public LibraryItem create(LibraryItem item) {
        validate(item);
        item.setId(null);
        return itemRepository.save(item);
    }
    public LibraryItem update(Long id, LibraryItem changes) {
        LibraryItem existing = findById(id);
        validate(changes);
        if (existing.getClass() != changes.getClass()) {
            throw new BadRequestException("Item " + id + " is a " + existing.getClass().getSimpleName()
                    + ". Its type cannot be changed");
        }
        changes.setId(id);
        return itemRepository.save(changes);
    }
    public void delete(Long id) {
        findById(id);
        itemRepository.deleteById(id);
    }
    public List<LoanEvent> findHistory(Long itemId) {
        findById(itemId);
        return loanEventRepository.findByItemId(itemId).stream()
                .sorted((a, b) -> a.getId().compareTo(b.getId()))
                .toList();
    }
    private void validate(LibraryItem item) {
        if (item.getTitle() == null || item.getTitle().isBlank()) {
            throw new BadRequestException("Item title must not be blank");
        }
    }
}
