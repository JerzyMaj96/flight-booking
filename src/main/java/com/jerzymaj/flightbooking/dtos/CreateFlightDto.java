package com.jerzymaj.flightbooking.dtos;

import com.jerzymaj.flightbooking.models.enums.TripType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public record CreateFlightDto(@NotBlank String flightNumber, @NotBlank String departurePlace,
                              @NotBlank String arrivalPlace,
                              @NotNull LocalDateTime departureTime, @NotNull @Positive Integer durationMinutes,
                              @NotNull TripType tripType
) {
}
