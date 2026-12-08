package com.jerzymaj.flightbooking.repos;

import com.jerzymaj.flightbooking.models.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
}
