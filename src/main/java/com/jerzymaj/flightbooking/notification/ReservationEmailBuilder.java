package com.jerzymaj.flightbooking.notification;

import com.jerzymaj.flightbooking.models.Flight;
import com.jerzymaj.flightbooking.models.Passenger;
import com.jerzymaj.flightbooking.models.Reservation;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;

@Component
public class ReservationEmailBuilder {

    private static final DateTimeFormatter EMAIL_DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public String buildConfirmationEmail(Passenger passenger, Flight flight, Reservation reservation) {
        String departure = flight.getDepartureTime().format(EMAIL_DATE_FORMAT);

        return """
                Dear %s %s,

                your reservation has been confirmed.

                Reservation number: %s
                Flight number:      %s
                Route:              %s -> %s
                Departure:          %s
                Seat:               %s

                Please arrive at the airport in good time before departure.

                Have a pleasant flight!
                Flight Booking
                """.formatted(
                passenger.getFirstName(),
                passenger.getLastName(),
                reservation.getReservationNumber(),
                flight.getFlightNumber(),
                flight.getDeparturePlace(),
                flight.getArrivalPlace(),
                departure,
                reservation.getSeatNumber()
        );
    }
}
