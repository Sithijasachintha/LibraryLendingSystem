package com.LibraryLendingSystem.service.limit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import com.LibraryLendingSystem.model.MembershipTier;

@Component
@ConditionalOnProperty(name = "library.loan-limit.rule", havingValue = "tier")
public class TierLoanLimitRule implements LoanLimitRule {
    private final int standardLimit;
    private final int studentLimit;
    private final int staffLimit;
    public TierLoanLimitRule(
            @Value("${library.loan-limit.standard}") int standardLimit,
            @Value("${library.loan-limit.student}") int studentLimit,
            @Value("${library.loan-limit.staff}") int staffLimit) {
        this.standardLimit = standardLimit;
        this.studentLimit = studentLimit;
        this.staffLimit = staffLimit;
    }
    @Override
    public int maxActiveLoans(MembershipTier tier) {
        return switch (tier) {
            case STANDARD -> standardLimit;
            case STUDENT -> studentLimit;
            case STAFF -> staffLimit;
        };
    }
}
