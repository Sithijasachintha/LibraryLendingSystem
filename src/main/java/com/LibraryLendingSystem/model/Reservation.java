package com.LibraryLendingSystem.model;

import java.time.LocalDate;
import com.LibraryLendingSystem.repository.Identifiable;

public class Reservation implements Identifiable<Long>{

    private Long id;
    private Long memberId;
    private Long itemId;
    private LocalDate reservedOn;

    public Reservation() {
    }

    public Reservation(Long id, Long memberId, Long itemId, LocalDate reservedOn) {
        this.id = id;
        this.memberId = memberId;
        this.itemId = itemId;
        this.reservedOn = reservedOn;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getMemberId() { return memberId; }
    public void setMemberId(Long memberId) { this.memberId = memberId; }

    public Long getItemId() { return itemId; }
    public void setItemId(Long itemId) { this.itemId = itemId; }

    public LocalDate getReservedOn() { return reservedOn; }
    public void setReservedOn(LocalDate reservedOn) { this.reservedOn = reservedOn; }
}