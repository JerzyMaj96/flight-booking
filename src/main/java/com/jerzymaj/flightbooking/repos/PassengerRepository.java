package com.jerzymaj.flightbooking.repos;

import com.jerzymaj.flightbooking.models.Passenger;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PassengerRepository extends JpaRepository<Passenger, Long> {
}
