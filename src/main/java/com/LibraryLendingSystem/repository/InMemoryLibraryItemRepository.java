package com.LibraryLendingSystem.repository;

import org.springframework.stereotype.Repository;
import com.LibraryLendingSystem.model.Book;
import com.LibraryLendingSystem.model.DVD;
import com.LibraryLendingSystem.model.Journal;
import com.LibraryLendingSystem.model.LibraryItem;
@Repository
public class InMemoryLibraryItemRepository extends InMemoryCrudStore<LibraryItem> implements
        LibraryItemRepository {
    public InMemoryLibraryItemRepository() {
        save(new Book(null, "Dune", "Frank Herbert", "978-0441172719"));
        save(new Book(null, "Clean Code", "Robert C. Martin", "978-0132350884"));
        save(new Book(null, "The Hobbit", "J. R. R. Tolkien", "978-0261102217"));
        save(new DVD(null, "Interstellar", "Christopher Nolan", 169));
        save(new DVD(null, "Spirited Away", "Hayao Miyazaki", 125));
        save(new Journal(null, "Nature", 612));
    }
}
