package com.jerzymaj.flightbooking.repos;

import com.jerzymaj.flightbooking.models.Reservation;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @Override
    @EntityGraph(attributePaths = {"flight", "passenger"})
    List<Reservation> findAll();

    @Override
    @EntityGraph(attributePaths = {"flight", "passenger"})
    Optional<Reservation> findById(Long id);

    boolean existsByFlightIdAndSeatNumber(Long flightId, String seatNumber);
}
