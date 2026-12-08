package com.jerzymaj.flightbooking.mappers;

import com.jerzymaj.flightbooking.dtos.PassengerDto;
import com.jerzymaj.flightbooking.models.Passenger;

public final class PassengerMapper {

    private PassengerMapper() {}

    public static PassengerDto toDto(Passenger passenger) {
        return  PassengerDto.builder()
                .id(passenger.getId())
                .firstName(passenger.getFirstName())
                .lastName(passenger.getLastName())
                .email(passenger.getEmail())
                .phoneNumber(passenger.getPhoneNumber())
                .build();
    }
}
