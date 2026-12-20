package com.LibraryLendingSystem.repository;

import com.LibraryLendingSystem.model.Reservation;

import java.util.List;

public interface ReservationRepository extends CrudStore<Reservation, Long> {

    List<Reservation> findByMemberId(Long memberId);
}