package com.jerzymaj.flightbooking.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Builder;

@Builder
public record CreateReservationDto(@NotNull Long flightId, @NotNull Long passengerId,
                                   @NotBlank @Pattern(regexp = "^[0-9]{1,2}[A-F]$",
                                           message = "Seat number must be a row number followed by a letter A-F, e.g. 12A")
                                   String seatNumber
) {
}
