package com.LibraryLendingSystem.service.limit;
import org.junit.jupiter.api.Test;
import com.LibraryLendingSystem.model.MembershipTier;
import static org.junit.jupiter.api.Assertions.assertEquals;
class LoanLimitRuleTest {
    @Test
    void standardRuleGivesSameLimitForEveryTier() {
        LoanLimitRule rule = new StandardLoanLimitRule(5);
        assertEquals(5, rule.maxActiveLoans(MembershipTier.STANDARD));
        assertEquals(5, rule.maxActiveLoans(MembershipTier.STUDENT));
        assertEquals(5, rule.maxActiveLoans(MembershipTier.STAFF));
    }

    @Test
    void tierRuleGivesLimitPerTier() {
        LoanLimitRule rule = new TierLoanLimitRule(3, 5, 8);
        assertEquals(3, rule.maxActiveLoans(MembershipTier.STANDARD));
        assertEquals(5, rule.maxActiveLoans(MembershipTier.STUDENT));
        assertEquals(8, rule.maxActiveLoans(MembershipTier.STAFF));
    }
}
