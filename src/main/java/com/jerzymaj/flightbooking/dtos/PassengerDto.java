package com.jerzymaj.flightbooking.dtos;

import lombok.Builder;

@Builder
public record PassengerDto(Long id, String firstName, String lastName, String email, String phoneNumber) {
}
