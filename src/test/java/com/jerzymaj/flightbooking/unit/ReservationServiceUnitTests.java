package com.jerzymaj.flightbooking.unit;

import com.jerzymaj.flightbooking.dtos.CreateReservationDto;
import com.jerzymaj.flightbooking.dtos.UpdateReservationDto;
import com.jerzymaj.flightbooking.exceptions.ExistingReservationException;
import com.jerzymaj.flightbooking.exceptions.FlightNotFoundException;
import com.jerzymaj.flightbooking.exceptions.ReservationNotFoundException;
import com.jerzymaj.flightbooking.models.Flight;
import com.jerzymaj.flightbooking.models.Passenger;
import com.jerzymaj.flightbooking.models.Reservation;
import com.jerzymaj.flightbooking.models.enums.TripType;
import com.jerzymaj.flightbooking.notification.NotificationSender;
import com.jerzymaj.flightbooking.notification.ReservationEmailBuilder;
import com.jerzymaj.flightbooking.repos.FlightRepository;
import com.jerzymaj.flightbooking.repos.PassengerRepository;
import com.jerzymaj.flightbooking.repos.ReservationRepository;
import com.jerzymaj.flightbooking.services.ReservationService;
import jakarta.mail.MessagingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ReservationServiceUnitTests {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private PassengerRepository passengerRepository;

    @Mock
    private FlightRepository flightRepository;

    @Mock
    private ReservationEmailBuilder emailBuilder;

    @Mock
    private NotificationSender notificationSender;

    @InjectMocks
    private ReservationService reservationService;

    private Passenger testPassenger;
    private Flight testFlight;
    private Reservation testReservation;

    @BeforeEach
    public void setUp() {
        testFlight = Flight.builder()
                .id(1L)
                .flightNumber("LO123")
                .departurePlace("Warsaw")
                .arrivalPlace("London")
                .departureTime(LocalDateTime.of(2026, 12, 20, 8, 0))
                .durationMinutes(150)
                .tripType(TripType.ONE_WAY)
                .build();

        testPassenger = Passenger.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phoneNumber("+48123456789")
                .build();

        testReservation = Reservation.builder()
                .id(1L)
                .reservationNumber("FB-12345678")
                .flight(testFlight)
                .passenger(testPassenger)
                .seatNumber("12A")
                .build();
    }

    @Test
    public void createReservation_IfSuccess() throws MessagingException {
        CreateReservationDto createReservationDto = CreateReservationDto.builder()
                .passengerId(testPassenger.getId())
                .flightId(testFlight.getId())
                .seatNumber("12A")
                .build();

        when(passengerRepository.findById(testPassenger.getId())).thenReturn(Optional.of(testPassenger));
        when(flightRepository.findById(testFlight.getId())).thenReturn(Optional.of(testFlight));
        when(reservationRepository.existsByFlightIdAndSeatNumber(testFlight.getId(), "12A")).thenReturn(false);
        when(emailBuilder.buildConfirmationEmail(eq(testPassenger), eq(testFlight), any(Reservation.class))).thenReturn("Email content");

        Reservation actualResult = reservationService.createReservation(createReservationDto);

        assertEquals(testReservation.getFlight(), actualResult.getFlight());
        assertTrue(actualResult.getReservationNumber().startsWith("FB-"));
        assertEquals(testReservation.getPassenger(), actualResult.getPassenger());
        assertEquals(testReservation.getSeatNumber(), actualResult.getSeatNumber());
        verify(reservationRepository).save(any(Reservation.class));
        verify(notificationSender).sendNotification(
                testPassenger.getEmail(),
                "Reservation confirmation " + actualResult.getReservationNumber(),
                "Email content"
        );
    }

    @Test
    public void createReservation_IfSeatAlreadyTaken() throws MessagingException {

        CreateReservationDto createReservationDto = CreateReservationDto.builder()
                .passengerId(testPassenger.getId())
                .flightId(testFlight.getId())
                .seatNumber("12A")
                .build();

        when(passengerRepository.findById(testPassenger.getId())).thenReturn(Optional.of(testPassenger));
        when(flightRepository.findById(testFlight.getId())).thenReturn(Optional.of(testFlight));
        when(reservationRepository.existsByFlightIdAndSeatNumber(testFlight.getId(), "12A")).thenReturn(true);

        assertThrows(ExistingReservationException.class,
                () -> reservationService.createReservation(createReservationDto));

        verify(reservationRepository, never()).save(any());
        verify(notificationSender, never()).sendNotification(any(), any(), any());
    }

    @Test
    public void createReservation_IfFlightNotFound() throws MessagingException {

        CreateReservationDto createReservationDto = CreateReservationDto.builder()
                .passengerId(testPassenger.getId())
                .flightId(99L)
                .seatNumber("12A")
                .build();

        when(passengerRepository.findById(testPassenger.getId())).thenReturn(Optional.of(testPassenger));
        when(flightRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(FlightNotFoundException.class,
                () -> reservationService.createReservation(createReservationDto));

        verify(reservationRepository, never()).save(any());
        verify(notificationSender, never()).sendNotification(any(), any(), any());
    }

    @Test
    public void testGetAllReservations_IfSuccess() {

        when(reservationRepository.findAll()).thenReturn(List.of(testReservation));

        List<Reservation> actualResult = reservationService.getAllReservations();

        assertEquals(1, actualResult.size());
        assertEquals(testReservation, actualResult.getFirst());
    }

    @Test
    public void testGetReservationById_IfSuccess() {

        when(reservationRepository.findById(testReservation.getId())).thenReturn(Optional.of(testReservation));

        Reservation actualResult = reservationService.getReservationById(testReservation.getId());

        assertEquals(testReservation, actualResult);
    }

    @Test
    public void testGetReservationById_IfNotFound() {

        when(reservationRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(ReservationNotFoundException.class, () -> reservationService.getReservationById(99L));
    }

    @Test
    public void updateReservation_IfSuccess() {

        UpdateReservationDto updateReservationDto = new UpdateReservationDto("14C");

        when(reservationRepository.findById(testReservation.getId())).thenReturn(Optional.of(testReservation));
        when(reservationRepository.existsByFlightIdAndSeatNumber(testFlight.getId(), "14C")).thenReturn(false);

        Reservation actualResult = reservationService.updateReservation(testReservation.getId(), updateReservationDto);

        assertEquals("14C", actualResult.getSeatNumber());
    }

    @Test
    public void updateReservation_IfSeatAlreadyTaken() {

        UpdateReservationDto updateReservationDto = new UpdateReservationDto("14C");

        when(reservationRepository.findById(testReservation.getId())).thenReturn(Optional.of(testReservation));
        when(reservationRepository.existsByFlightIdAndSeatNumber(testFlight.getId(), "14C")).thenReturn(true);

        assertThrows(ExistingReservationException.class,
                () -> reservationService.updateReservation(testReservation.getId(), updateReservationDto));

        assertEquals("12A", testReservation.getSeatNumber());
    }

    @Test
    public void updateReservation_IfSameSeat_DoesNotCheckAvailability() {

        UpdateReservationDto updateReservationDto = new UpdateReservationDto("12A");

        when(reservationRepository.findById(testReservation.getId())).thenReturn(Optional.of(testReservation));

        Reservation actualResult = reservationService.updateReservation(testReservation.getId(), updateReservationDto);

        assertEquals("12A", actualResult.getSeatNumber());
        verify(reservationRepository, never()).existsByFlightIdAndSeatNumber(anyLong(), anyString());
    }

    @Test
    public void updateReservation_IfReservationNotFound() {

        UpdateReservationDto updateReservationDto = new UpdateReservationDto("14C");

        when(reservationRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(ReservationNotFoundException.class,
                () -> reservationService.updateReservation(99L, updateReservationDto));
    }

    @Test
    public void testDeleteReservation_IfSuccess() {

        when(reservationRepository.findById(testReservation.getId())).thenReturn(Optional.of(testReservation));

        reservationService.deleteReservationById(testReservation.getId());

        verify(reservationRepository).delete(testReservation);
    }

    @Test
    public void testDeleteReservation_IfNotFound() {

        when(reservationRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(ReservationNotFoundException.class, () -> reservationService.deleteReservationById(99L));

        verify(reservationRepository, never()).delete(any());
    }
}
