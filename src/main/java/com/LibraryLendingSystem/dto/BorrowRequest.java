package com.LibraryLendingSystem.dto;

public class BorrowRequest {
    private Long memberId;
    private Long itemId;
    public BorrowRequest() {
    }
    public BorrowRequest(Long memberId, Long itemId) {
        this.memberId = memberId;
        this.itemId = itemId;
    }
    public Long getMemberId() { return memberId; }
    public void setMemberId(Long memberId) { this.memberId = memberId; }
    public Long getItemId() { return itemId; }
    public void setItemId(Long itemId) { this.itemId = itemId; }
}