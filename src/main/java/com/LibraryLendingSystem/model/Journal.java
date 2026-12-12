package com.LibraryLendingSystem.model;

public class Journal extends LibraryItem {
    private int issueNumber;

    public Journal() {
    }

    public Journal(Long id, String title, int issueNumber) {
        super(id, title);
        this.issueNumber = issueNumber;
    }

    @Override
    public int getLoanPeriodDays() {
        return 3;
    }

    public int getIssueNumber() {
        return issueNumber;
    }

    public void setIssueNumber(int issueNumber) {
        this.issueNumber = issueNumber;
    }
}
