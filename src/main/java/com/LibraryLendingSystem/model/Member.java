package com.LibraryLendingSystem.model;

import com.LibraryLendingSystem.repository.Identifiable;

public class Member implements Identifiable<Long> {
    private Long id;
    private String name;
    private String email;
    private MembershipTier tier;

    public Member(){
    }

    public Member(Long id, String name, String email, MembershipTier tier){
        this.id=id;
        this.name=name;
        this.email=email;
        this.tier=tier;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public MembershipTier getTier() {
        return tier;
    }

    public void setTier(MembershipTier tier) {
        this.tier = tier;
    }
}
