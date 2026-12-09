package com.jerzymaj.flightbooking.dtos;

import com.jerzymaj.flightbooking.models.enums.TripType;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record UpdateFlightDto(@Size(min = 1) String flightNumber, @Size(min = 1) String departurePlace,
                              @Size(min = 1) String arrivalPlace,
                              LocalDateTime departureTime, @Positive Integer durationMinutes, TripType tripType
) {
}
