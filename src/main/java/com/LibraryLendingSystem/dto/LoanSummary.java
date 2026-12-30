package com.LibraryLendingSystem.dto;

public class LoanSummary {
    private long total;
    private long active;
    private long overdue;
    private long returned;

    public LoanSummary() {
    }

    public LoanSummary(long total, long active, long overdue, long returned) {
        this.total = total;
        this.active = active;
        this.overdue = overdue;
        this.returned = returned;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public long getActive() {
        return active;
    }

    public void setActive(long active) {
        this.active = active;
    }

    public long getOverdue() {
        return overdue;
    }

    public void setOverdue(long overdue) {
        this.overdue = overdue;
    }

    public long getReturned() {
        return returned;
    }

    public void setReturned(long returned) {
        this.returned = returned;
    }
}