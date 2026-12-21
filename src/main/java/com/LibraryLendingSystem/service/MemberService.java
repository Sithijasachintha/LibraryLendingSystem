package com.LibraryLendingSystem.service;

import com.LibraryLendingSystem.exception.BadRequestException;
import com.LibraryLendingSystem.exception.NotFoundException;
import com.LibraryLendingSystem.model.Member;
import com.LibraryLendingSystem.repository.MemberRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MemberService {

    private final MemberRepository memberRepository;

    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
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
        member.setId(null);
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
        findById(id);
        memberRepository.deleteById(id);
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