package com.LibraryLendingSystem.model;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.LibraryLendingSystem.repository.Identifiable;


@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property ="type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = Book.class, name = "BOOK"),
        @JsonSubTypes.Type(value = DVD.class, name = "DVD"),
        @JsonSubTypes.Type(value = Journal.class, name = "JOURNAL")
})
public abstract class LibraryItem implements Identifiable<Long> {
    private Long id;
    private String title;
    protected LibraryItem() {
    }
    protected LibraryItem(Long id, String title) {
        this.id = id;
        this.title = title;
    }
    public abstract int getLoanPeriodDays();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}
