package com.LibraryLendingSystem.model;
import com.LibraryLendingSystem.repository.Identifiable;
import java.time.LocalDate;

public class LoanEvent implements Identifiable<Long> {

    private Long id;
    private Long itemId;
    private Long loanId;
    private Long memberId;
    private LoanEventType type;
    private LocalDate date;

    public LoanEvent() {
    }

    public LoanEvent(Long id, Long itemId, Long loanId, Long memberId, LoanEventType type, LocalDate date) {
        this.id = id;
        this.itemId = itemId;
        this.loanId = loanId;
        this.memberId = memberId;
        this.type = type;
        this.date = date;
    }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getItemId() { return itemId; }
    public void setItemId(Long itemId) { this.itemId = itemId; }

    public Long getLoanId() { return loanId; }
    public void setLoanId(Long loanId) { this.loanId = loanId; }

    public Long getMemberId() { return memberId; }
    public void setMemberId(Long memberId) { this.memberId = memberId; }

    public LoanEventType getType() { return type; }
    public void setType(LoanEventType type) { this.type = type; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
}