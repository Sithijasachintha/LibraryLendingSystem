package com.LibraryLendingSystem.controller;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import com.LibraryLendingSystem.model.Loan;
import com.LibraryLendingSystem.model.Member;
import com.LibraryLendingSystem.model.Reservation;
import com.LibraryLendingSystem.service.MemberService;
import java.util.List;
@RestController
@RequestMapping("/members")
public class MemberController {
    private final MemberService memberService;
    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a member")
    public Member create(@RequestBody Member member) {
        return memberService.create(member);
    }
    @GetMapping
    @Operation(summary = "List all members")
    public List<Member> findAll() {
        return memberService.findAll();
    }
    @GetMapping("/{id}")
    @Operation(summary = "Get one member by ID")
    public Member findById(@PathVariable Long id) {
        return memberService.findById(id);
    }
    @PutMapping("/{id}")
    @Operation(summary = "Update a member, including the tier")
    public Member update(@PathVariable Long id, @RequestBody Member member) {
        return memberService.update(id, member);
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a member")
    public void delete(@PathVariable Long id) {
        memberService.delete(id);
    }
    @GetMapping("/{id}/loans")
    @Operation(summary = "List the loans of one member")
    public List<Loan> findLoans(@PathVariable Long id) {
        return memberService.findLoans(id);
    }
    @GetMapping("/{id}/reservations")
    @Operation(summary = "List the reservations of one member")
    public List<Reservation> findReservations(@PathVariable Long id) {
        return memberService.findReservations(id);
    }
}
