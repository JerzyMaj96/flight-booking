package com.jerzymaj.flightbooking.services;

import com.jerzymaj.flightbooking.dtos.CreatePassengerDto;
import com.jerzymaj.flightbooking.exceptions.ExistingPassengerException;
import com.jerzymaj.flightbooking.exceptions.PassengerNotFoundException;
import com.jerzymaj.flightbooking.models.Passenger;
import com.jerzymaj.flightbooking.repos.PassengerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PassengerService {

    public final PassengerRepository passengerRepository;

    public Passenger createPassenger(CreatePassengerDto createPassengerDto) {
        if (passengerRepository.existsByEmail(createPassengerDto.email())) {
            throw new ExistingPassengerException("Passenger with email " + createPassengerDto.email() + " already exists.");
        }

        Passenger passenger = Passenger.builder()
                .firstName(createPassengerDto.firstName())
                .lastName(createPassengerDto.lastName())
                .email(createPassengerDto.email())
                .phoneNumber(createPassengerDto.phoneNumber())
                .build();
        return passengerRepository.save(passenger);
    }

    public Passenger getPassengerById(Long id) {
        return passengerRepository.findById(id)
                .orElseThrow(() -> new PassengerNotFoundException("Passenger not found with id: " + id));
    }

    public void deletePassengerById(Long id) {
        if (!passengerRepository.existsById(id)) {
            throw new PassengerNotFoundException("Passenger not found with id: " + id);
        }
        passengerRepository.deleteById(id);
    }
}
