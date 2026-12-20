package com.LibraryLendingSystem.repository;

import com.LibraryLendingSystem.model.Reservation;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public class InMemoryReservationRepository extends InMemoryCrudStore<Reservation> implements ReservationRepository {

    public InMemoryReservationRepository() {
        LocalDate today = LocalDate.now();
        save(new Reservation(null, 2L, 1L, today.minusDays(3)));
        save(new Reservation(null, 3L, 1L, today.minusDays(2)));
        save(new Reservation(null, 5L, 4L, today.minusDays(1)));
        save(new Reservation(null, 6L, 6L, today));
        save(new Reservation(null, 1L, 5L, today));
    }

    @Override
    public List<Reservation> findByMemberId(Long memberId) {
        return store.values().stream()
                .filter(r -> r.getMemberId().equals(memberId))
                .toList();
    }
}