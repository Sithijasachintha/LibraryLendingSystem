package com.LibraryLendingSystem.repository;

import com.LibraryLendingSystem.model.MembershipTier;
import com.LibraryLendingSystem.model.Member;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryMemberRepository extends InMemoryCrudStore<Member> implements MemberRepository {

    public InMemoryMemberRepository() {
        save(new Member(null, "Nimal Perera", "nimal@example.com", MembershipTier.STANDARD));
        save(new Member(null, "Kamala Silva", "kamala@example.com", MembershipTier.STUDENT));
        save(new Member(null, "Arjun Fernando", "arjun@example.com", MembershipTier.STAFF));
        save(new Member(null, "Sithara Jayasuriya", "sithara@example.com", MembershipTier.STANDARD));
        save(new Member(null, "Ruwan Bandara", "ruwan@example.com", MembershipTier.STUDENT));
        save(new Member(null, "Fathima Rizwan", "fathima@example.com", MembershipTier.STAFF));
    }
}
