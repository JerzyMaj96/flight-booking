package com.jerzymaj.flightbooking.services;

import com.jerzymaj.flightbooking.dtos.CreateReservationDto;
import com.jerzymaj.flightbooking.dtos.UpdateReservationDto;
import com.jerzymaj.flightbooking.exceptions.ExistingReservationException;
import com.jerzymaj.flightbooking.exceptions.FlightNotFoundException;
import com.jerzymaj.flightbooking.exceptions.PassengerNotFoundException;
import com.jerzymaj.flightbooking.exceptions.ReservationNotFoundException;
import com.jerzymaj.flightbooking.models.Flight;
import com.jerzymaj.flightbooking.models.Passenger;
import com.jerzymaj.flightbooking.models.Reservation;
import com.jerzymaj.flightbooking.notification.NotificationSender;
import com.jerzymaj.flightbooking.notification.ReservationEmailBuilder;
import com.jerzymaj.flightbooking.repos.FlightRepository;
import com.jerzymaj.flightbooking.repos.PassengerRepository;
import com.jerzymaj.flightbooking.repos.ReservationRepository;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final PassengerRepository passengerRepository;
    private final FlightRepository flightRepository;
    private final ReservationEmailBuilder emailBuilder;
    private final NotificationSender notificationSender;

    public Reservation createReservation(CreateReservationDto createReservationDto) throws MessagingException {
        Passenger passenger = passengerRepository.findById(createReservationDto.passengerId())
                .orElseThrow(() -> new PassengerNotFoundException("Passenger not found with id: " + createReservationDto.passengerId()));

        Flight flight = flightRepository.findById(createReservationDto.flightId())
                .orElseThrow(() -> new FlightNotFoundException("Flight not found with id: " + createReservationDto.flightId()));

        if (reservationRepository.existsByFlightIdAndSeatNumber(createReservationDto.flightId(), createReservationDto.seatNumber())) {
            throw new ExistingReservationException("Seat " + createReservationDto.seatNumber() + " is already taken for flight " + flight.getFlightNumber());
        }

        Reservation reservation = Reservation.builder()
                .reservationNumber(generateReservationNumber())
                .flight(flight)
                .passenger(passenger)
                .seatNumber(createReservationDto.seatNumber())
                .build();

        reservationRepository.save(reservation);

        notificationSender.sendNotification(
                passenger.getEmail(),
                "Reservation confirmation " + reservation.getReservationNumber(),
                emailBuilder.buildConfirmationEmail(passenger, flight, reservation)
        );

        return reservation;
    }

    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    public Reservation getReservationById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ReservationNotFoundException("Reservation not found with id: " + id));
    }

    @Transactional
    public Reservation updateReservation(Long id, UpdateReservationDto updateReservationDto) {
        Reservation reservation = getReservationById(id);

        if (updateReservationDto.seatNumber().equals(reservation.getSeatNumber())) {
            return reservation;
        }

        if (reservationRepository.existsByFlightIdAndSeatNumber(reservation.getFlight().getId(), updateReservationDto.seatNumber())) {
            throw new ExistingReservationException("Seat " + updateReservationDto.seatNumber() + " is already taken for flight " + reservation.getFlight().getFlightNumber());
        }

        reservation.setSeatNumber(updateReservationDto.seatNumber());

        return reservation;
    }

    public void deleteReservationById(Long id) {
        Reservation reservation = getReservationById(id);
        reservationRepository.delete(reservation);
    }

    private String generateReservationNumber() {
        return "FB-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
