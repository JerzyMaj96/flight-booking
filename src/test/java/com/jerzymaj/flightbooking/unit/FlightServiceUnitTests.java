package com.jerzymaj.flightbooking.unit;

import com.jerzymaj.flightbooking.dtos.CreateFlightDto;
import com.jerzymaj.flightbooking.dtos.UpdateFlightDto;
import com.jerzymaj.flightbooking.exceptions.ExistingFlightException;
import com.jerzymaj.flightbooking.exceptions.FlightNotFoundException;
import com.jerzymaj.flightbooking.models.Flight;
import com.jerzymaj.flightbooking.models.enums.TripType;
import com.jerzymaj.flightbooking.repos.FlightRepository;
import com.jerzymaj.flightbooking.services.FlightService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class FlightServiceUnitTests {

    @Mock
    private FlightRepository flightRepository;

    @InjectMocks
    private FlightService flightService;

    private Flight testFlight;
    private CreateFlightDto createFlightDto;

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

        createFlightDto = CreateFlightDto.builder()
                .flightNumber("LO123")
                .departurePlace("Warsaw")
                .arrivalPlace("London")
                .departureTime(LocalDateTime.of(2026, 12, 20, 8, 0))
                .durationMinutes(150)
                .tripType(TripType.ONE_WAY)
                .build();
    }

    @Test
    public void testCreateFlight_IfSuccess() {

        when(flightRepository.existsByFlightNumberAndDepartureTime(createFlightDto.flightNumber(), createFlightDto.departureTime()))
                .thenReturn(false);
        when(flightRepository.save(any(Flight.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Flight createdFlight = flightService.createFlight(createFlightDto);

        assertEquals(createFlightDto.flightNumber(), createdFlight.getFlightNumber());
        assertEquals(createFlightDto.departurePlace(), createdFlight.getDeparturePlace());
        assertEquals(createFlightDto.arrivalPlace(), createdFlight.getArrivalPlace());
        assertEquals(createFlightDto.departureTime(), createdFlight.getDepartureTime());
        assertEquals(createFlightDto.durationMinutes(), createdFlight.getDurationMinutes());
        assertEquals(createFlightDto.tripType(), createdFlight.getTripType());
    }

    @Test
    public void testCreateFlight_IfFlightAlreadyExists() {

        when(flightRepository.existsByFlightNumberAndDepartureTime(createFlightDto.flightNumber(), createFlightDto.departureTime()))
                .thenReturn(true);

        assertThrows(ExistingFlightException.class, () -> flightService.createFlight(createFlightDto));

        verify(flightRepository, never()).save(any());
    }

    @Test
    public void testUpdateFlight_IfSuccess() {
        UpdateFlightDto updateFlightDto = UpdateFlightDto.builder()
                .flightNumber("LO456")
                .departurePlace("Berlin")
                .arrivalPlace("Paris")
                .departureTime(LocalDateTime.of(2026, 12, 21, 10, 0))
                .durationMinutes(120)
                .tripType(TripType.ROUND_TRIP)
                .build();

        when(flightRepository.findById(testFlight.getId())).thenReturn(Optional.of(testFlight));
        when(flightRepository.existsByFlightNumberAndDepartureTimeAndIdNot(updateFlightDto.flightNumber(), updateFlightDto.departureTime(), testFlight.getId()))
                .thenReturn(false);

        Flight updatedFlight = flightService.updateFlight(testFlight.getId(), updateFlightDto);

        assertEquals(updateFlightDto.flightNumber(), updatedFlight.getFlightNumber());
        assertEquals(updateFlightDto.departurePlace(), updatedFlight.getDeparturePlace());
        assertEquals(updateFlightDto.arrivalPlace(), updatedFlight.getArrivalPlace());
        assertEquals(updateFlightDto.departureTime(), updatedFlight.getDepartureTime());
        assertEquals(updateFlightDto.durationMinutes(), updatedFlight.getDurationMinutes());
        assertEquals(updateFlightDto.tripType(), updatedFlight.getTripType());
    }

    @Test
    public void testUpdateFlight_IfFlightAlreadyExists() {
        UpdateFlightDto updateFlightDto = UpdateFlightDto.builder()
                .flightNumber("LO456")
                .departureTime(LocalDateTime.of(2026, 12, 21, 10, 0))
                .build();

        when(flightRepository.findById(testFlight.getId())).thenReturn(Optional.of(testFlight));
        when(flightRepository.existsByFlightNumberAndDepartureTimeAndIdNot(updateFlightDto.flightNumber(), updateFlightDto.departureTime(), testFlight.getId()))
                .thenReturn(true);

        assertThrows(ExistingFlightException.class, () -> flightService.updateFlight(testFlight.getId(), updateFlightDto));
    }

    @Test
    public void testUpdateFlight_IfFlightDoesNotExist() {
        UpdateFlightDto updateFlightDto = UpdateFlightDto.builder()
                .flightNumber("LO456")
                .departureTime(LocalDateTime.of(2026, 12, 21, 10, 0))
                .build();

        when(flightRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(FlightNotFoundException.class, () -> flightService.updateFlight(99L, updateFlightDto));
    }

    @Test
    public void testGetAllFlights_IfSuccess() {

        when(flightRepository.findAll()).thenReturn(List.of(testFlight));

        List<Flight> actualResult = flightService.getAllFlights();

        assertEquals(1, actualResult.size());
        assertEquals(testFlight, actualResult.getFirst());
    }

    @Test
    public void testGetFlightById_IfSuccess() {

        when(flightRepository.findById(testFlight.getId())).thenReturn(Optional.of(testFlight));

        Flight actualResult = flightService.getFlightById(testFlight.getId());

        assertEquals(testFlight, actualResult);
    }

    @Test
    public void testGetFlightById_IfNotFound() {

        when(flightRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(FlightNotFoundException.class, () -> flightService.getFlightById(99L));
    }

    @Test
    public void testDeleteFlight_IfSuccess() {

        when(flightRepository.findById(testFlight.getId())).thenReturn(Optional.of(testFlight));

        flightService.deleteFlightById(testFlight.getId());

        verify(flightRepository).delete(testFlight);
    }

    @Test
    public void testDeleteFlight_IfNotFound() {

        when(flightRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(FlightNotFoundException.class, () -> flightService.deleteFlightById(99L));

        verify(flightRepository, never()).delete(any());
    }
}
