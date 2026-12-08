package com.jerzymaj.flightbooking.mappers;

import com.jerzymaj.flightbooking.dtos.FlightDto;
import com.jerzymaj.flightbooking.models.Flight;

public final class FlightMapper {

    private FlightMapper() {}

    public static FlightDto toDto(Flight flight) {
        return FlightDto.builder()
                .id(flight.getId())
                .flightNumber(flight.getFlightNumber())
                .departurePlace(flight.getDeparturePlace())
                .arrivalPlace(flight.getArrivalPlace())
                .departureTime(flight.getDepartureTime())
                .durationMinutes(flight.getDurationMinutes())
                .tripType(flight.getTripType())
                .build();
    }
}
