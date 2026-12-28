package com.LibraryLendingSystem.service.limit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import com.LibraryLendingSystem.model.MembershipTier;

@Component
@ConditionalOnProperty(name = "library.loan-limit.rule", havingValue = "standard", matchIfMissing = true)
public class StandardLoanLimitRule implements LoanLimitRule {
    private final int limit;
    public StandardLoanLimitRule(@Value("${library.loan-limit.standard-limit:5}") int limit) {
        this.limit = limit;
    }
    @Override
    public int maxActiveLoans(MembershipTier tier) {
        return limit;
    }
}