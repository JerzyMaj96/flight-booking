package com.jerzymaj.flightbooking.dtos;

import com.jerzymaj.flightbooking.models.enums.ReservationStatus;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record ReservationDto(Long id, String reservationNumber, Long flightId, String flightNumber,
                             LocalDateTime departureTime, Long passengerId, String passengerFirstName,
                             String passengerLastName, String seatNumber, ReservationStatus status) {
}
