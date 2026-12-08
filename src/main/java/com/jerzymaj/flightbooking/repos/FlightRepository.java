package com.jerzymaj.flightbooking.repos;

import com.jerzymaj.flightbooking.models.Flight;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

public interface FlightRepository extends JpaRepository<Flight, Long> {

    boolean existsByFlightNumberAndDepartureTime(String flightNumber, LocalDateTime departureTime);

    boolean existsByFlightNumberAndDepartureTimeAndIdNot(String flightNumber, LocalDateTime departureTime, Long id);
}
