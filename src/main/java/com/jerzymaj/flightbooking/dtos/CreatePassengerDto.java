package com.jerzymaj.flightbooking.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Builder;

@Builder
public record CreatePassengerDto(@NotBlank String firstName, @NotBlank String lastName, @NotBlank @Email String email,
                                 @NotBlank
                                 @Pattern(regexp = "^\\+[0-9]{10,15}$",
                                         message = "Phone number must be in international format, e.g. +48123456789")
                                 String phoneNumber
) {
}
