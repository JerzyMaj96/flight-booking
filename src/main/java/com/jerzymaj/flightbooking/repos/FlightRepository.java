package com.jerzymaj.flightbooking.repos;

import com.jerzymaj.flightbooking.models.Flight;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FlightRepository extends JpaRepository<Flight, Long> {
}
