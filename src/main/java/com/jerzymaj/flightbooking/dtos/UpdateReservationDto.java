package com.jerzymaj.flightbooking.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UpdateReservationDto(
        @NotBlank
        @Pattern(regexp = "^[0-9]{1,2}[A-F]$",
                message = "Seat number must be a row number followed by a letter A-F, e.g. 12A")
        String seatNumber
) {
}
