package com.jerzymaj.flightbooking.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record UpdatePassengerDto(@Size(min = 1) String firstName, @Size(min = 1) String lastName, @Email String email,
                                 @Pattern(regexp = "^\\+[0-9]{10,15}$",
                                         message = "Phone number must be in international format, e.g. +48123456789")
                                 String phoneNumber
) {
}
