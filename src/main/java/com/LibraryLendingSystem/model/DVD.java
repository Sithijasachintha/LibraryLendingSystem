package com.LibraryLendingSystem.model;

public class DVD extends LibraryItem{

    private String director;
    private int durationMinutes;

    public DVD(){
    }

    public DVD(Long id, String title, String director, int durationMinutes) {
        super(id,title);
        this.director=director;
        this.durationMinutes=durationMinutes;
    }

    @Override
    public int getLoanPeriodDays(){
        return 7;
    }

    public String getDirector() {
        return director;
    }

    public void setDirector(String director) {
        this.director = director;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }
}
