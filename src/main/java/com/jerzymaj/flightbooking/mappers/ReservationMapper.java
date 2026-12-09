package com.jerzymaj.flightbooking.mappers;

import com.jerzymaj.flightbooking.dtos.ReservationDto;
import com.jerzymaj.flightbooking.models.Reservation;

public final class ReservationMapper {

    private ReservationMapper() {}

    public static ReservationDto toDto(Reservation reservation) {
        return ReservationDto.builder()
                .id(reservation.getId())
                .reservationNumber(reservation.getReservationNumber())
                .flightId(reservation.getFlight().getId())
                .flightNumber(reservation.getFlight().getFlightNumber())
                .departureTime(reservation.getFlight().getDepartureTime())
                .passengerId(reservation.getPassenger().getId())
                .passengerFirstName(reservation.getPassenger().getFirstName())
                .passengerLastName(reservation.getPassenger().getLastName())
                .seatNumber(reservation.getSeatNumber())
                .status(reservation.getStatus())
                .build();
    }
}
