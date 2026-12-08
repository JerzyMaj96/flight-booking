package com.jerzymaj.flightbooking.dtos;

import com.jerzymaj.flightbooking.models.enums.TripType;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record FlightDto(Long id, String flightNumber, String departurePlace, String arrivalPlace,
                        LocalDateTime departureTime, Integer durationMinutes, TripType tripType) {
}
