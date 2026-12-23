package com.LibraryLendingSystem.service;

import com.LibraryLendingSystem.exception.BadRequestException;
import com.LibraryLendingSystem.exception.NotFoundException;
import com.LibraryLendingSystem.model.Reservation;
import com.LibraryLendingSystem.repository.LibraryItemRepository;
import com.LibraryLendingSystem.repository.MemberRepository;
import com.LibraryLendingSystem.repository.ReservationRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final MemberRepository memberRepository;
    private final LibraryItemRepository itemRepository;
    private final Clock clock;

    public ReservationService(ReservationRepository reservationRepository,
                              MemberRepository memberRepository,
                              LibraryItemRepository itemRepository,
                              Clock clock) {
        this.reservationRepository = reservationRepository;
        this.memberRepository = memberRepository;
        this.itemRepository = itemRepository;
        this.clock = clock;
    }

    public List<Reservation> findAll() {
        return reservationRepository.findAll();
    }

    public Reservation findById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Reservation " + id + " not found"));
    }

    public Reservation create(Reservation reservation) {
        validate(reservation);
        reservation.setId(null);
        if (reservation.getReservedOn() == null) {
            reservation.setReservedOn(LocalDate.now(clock));
        }
        return reservationRepository.save(reservation);
    }

    public Reservation update(Long id, Reservation changes) {
        Reservation existing = findById(id);
        validate(changes);
        existing.setMemberId(changes.getMemberId());
        existing.setItemId(changes.getItemId());
        if (changes.getReservedOn() != null) {
            existing.setReservedOn(changes.getReservedOn());
        }
        return reservationRepository.save(existing);
    }

    public void delete(Long id) {
        findById(id);
        reservationRepository.deleteById(id);
    }

    private void validate(Reservation reservation) {
        if (reservation.getMemberId() == null) {
            throw new BadRequestException("memberId is required");
        }
        if (reservation.getItemId() == null) {
            throw new BadRequestException("itemId is required");
        }
        if (memberRepository.findById(reservation.getMemberId()).isEmpty()) {
            throw new NotFoundException("Member " + reservation.getMemberId() + " not found");
        }
        if (itemRepository.findById(reservation.getItemId()).isEmpty()) {
            throw new NotFoundException("Item " + reservation.getItemId() + " not found");
        }
    }
}