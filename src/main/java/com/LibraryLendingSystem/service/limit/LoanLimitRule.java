package com.LibraryLendingSystem.service.limit;
import com.LibraryLendingSystem.model.MembershipTier;
public interface LoanLimitRule {
    int maxActiveLoans(MembershipTier tier);
}