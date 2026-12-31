package com.LibraryLendingSystem.repository;
import com.LibraryLendingSystem.model.LoanEvent;
import java.util.List;

public interface LoanEventRepository extends CrudStore<LoanEvent, Long> {
    List<LoanEvent> findByItemId(Long itemId);
}