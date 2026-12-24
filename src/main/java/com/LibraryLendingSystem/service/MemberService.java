package com.LibraryLendingSystem.service;

import org.springframework.stereotype.Service;
import com.LibraryLendingSystem.exception.BadRequestException;
import com.LibraryLendingSystem.exception.NotFoundException;
import com.LibraryLendingSystem.model.Loan;
import com.LibraryLendingSystem.model.Member;
import com.LibraryLendingSystem.model.Reservation;
import com.LibraryLendingSystem.repository.LoanRepository;
import com.LibraryLendingSystem.repository.MemberRepository;
import com.LibraryLendingSystem.repository.ReservationRepository;

import java.util.List;

@Service
public class MemberService {
    private final MemberRepository memberRepository;
    private final LoanRepository loanRepository;
    private final ReservationRepository reservationRepository;
    public MemberService(MemberRepository memberRepository,
                         LoanRepository loanRepository,
                         ReservationRepository reservationRepository) {
        this.memberRepository = memberRepository;
        this.loanRepository = loanRepository;
        this.reservationRepository = reservationRepository;
    }
    public List<Member> findAll() {
        return memberRepository.findAll();
    }
    public Member findById(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Member " + id + " not found"));
    }
    public Member create(Member member) {
        validate(member);
        member.setId(null);   // the repository gives a new ID
        return memberRepository.save(member);
    }
    public Member update(Long id, Member changes) {
        Member existing = findById(id);
        validate(changes);
        existing.setName(changes.getName());
        existing.setEmail(changes.getEmail());
        existing.setTier(changes.getTier());
        return memberRepository.save(existing);
    }
    public void delete(Long id) {
        findById(id);   // 404 if missing
        memberRepository.deleteById(id);
    }
    // F5: one member has many loans
    public List<Loan> findLoans(Long memberId) {
        findById(memberId);
        return loanRepository.findByMemberId(memberId);
    }
    // one member has many reservations
    public List<Reservation> findReservations(Long memberId) {
        findById(memberId);
        return reservationRepository.findByMemberId(memberId);
    }
    private void validate(Member member) {
        if (member.getName() == null || member.getName().isBlank()) {
            throw new BadRequestException("Member name must not be blank");
        }
        if (member.getEmail() == null || member.getEmail().isBlank()) {
            throw new BadRequestException("Member email must not be blank");
        }
        if (member.getTier() == null) {
            throw new BadRequestException("Member tier is required (STANDARD, STUDENT or STAFF)");
        }
    }
}