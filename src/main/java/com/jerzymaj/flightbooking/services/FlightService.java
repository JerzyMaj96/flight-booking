package com.jerzymaj.flightbooking.services;

import com.jerzymaj.flightbooking.dtos.CreateFlightDto;
import com.jerzymaj.flightbooking.dtos.UpdateFlightDto;
import com.jerzymaj.flightbooking.exceptions.ExistingFlightException;
import com.jerzymaj.flightbooking.exceptions.FlightNotFoundException;
import com.jerzymaj.flightbooking.models.Flight;
import com.jerzymaj.flightbooking.repos.FlightRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FlightService {

    private final FlightRepository flightRepository;

    public Flight createFlight(CreateFlightDto createFlightDto) {
        if (flightRepository.existsByFlightNumberAndDepartureTime(createFlightDto.flightNumber(), createFlightDto.departureTime())) {
            throw new ExistingFlightException("Flight " + createFlightDto.flightNumber() + " departing at "
                    + createFlightDto.departureTime() + " already exists.");
        }

        Flight flight = Flight.builder()
                .flightNumber(createFlightDto.flightNumber())
                .departurePlace(createFlightDto.departurePlace())
                .arrivalPlace(createFlightDto.arrivalPlace())
                .departureTime(createFlightDto.departureTime())
                .durationMinutes(createFlightDto.durationMinutes())
                .tripType(createFlightDto.tripType())
                .build();

        return flightRepository.save(flight);
    }

    public List<Flight> getAllFlights() {
        return flightRepository.findAll();
    }

    public Flight getFlightById(Long id) {
        return flightRepository.findById(id)
                .orElseThrow(() -> new FlightNotFoundException("Flight not found with id: " + id));
    }

    @Transactional
    public Flight updateFlight(Long id, UpdateFlightDto updateFlightDto) {
        Flight flight = getFlightById(id);

        String newFlightNumber = updateFlightDto.flightNumber() != null
                ? updateFlightDto.flightNumber()
                : flight.getFlightNumber();
        LocalDateTime newDepartureTime = updateFlightDto.departureTime() != null
                ? updateFlightDto.departureTime()
                : flight.getDepartureTime();

        if (flightRepository.existsByFlightNumberAndDepartureTimeAndIdNot(newFlightNumber, newDepartureTime, id)) {
            throw new ExistingFlightException("Flight " + newFlightNumber + " departing at "
                    + newDepartureTime + " already exists.");
        }

        flight.setFlightNumber(newFlightNumber);
        flight.setDepartureTime(newDepartureTime);

        if (updateFlightDto.departurePlace() != null) {
            flight.setDeparturePlace(updateFlightDto.departurePlace());
        }
        if (updateFlightDto.arrivalPlace() != null) {
            flight.setArrivalPlace(updateFlightDto.arrivalPlace());
        }
        if (updateFlightDto.durationMinutes() != null) {
            flight.setDurationMinutes(updateFlightDto.durationMinutes());
        }
        if (updateFlightDto.tripType() != null) {
            flight.setTripType(updateFlightDto.tripType());
        }

        return flight;
    }

    public void deleteFlightById(Long id) {
        Flight flight = getFlightById(id);
        flightRepository.delete(flight);
    }
}
