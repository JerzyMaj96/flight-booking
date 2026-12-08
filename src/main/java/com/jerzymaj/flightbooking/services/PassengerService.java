package com.jerzymaj.flightbooking.services;

import com.jerzymaj.flightbooking.dtos.CreatePassengerDto;
import com.jerzymaj.flightbooking.dtos.UpdatePassengerDto;
import com.jerzymaj.flightbooking.exceptions.ExistingPassengerException;
import com.jerzymaj.flightbooking.exceptions.PassengerNotFoundException;
import com.jerzymaj.flightbooking.models.Passenger;
import com.jerzymaj.flightbooking.repos.PassengerRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PassengerService {

    private final PassengerRepository passengerRepository;

    @Transactional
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

    public List<Passenger> getAllPassengers() {
        return passengerRepository.findAll();
    }

    public Passenger getPassengerById(Long id) {
        return passengerRepository.findById(id)
                .orElseThrow(() -> new PassengerNotFoundException("Passenger not found with id: " + id));
    }

    @Transactional
    public Passenger updatePassenger(Long id, UpdatePassengerDto updatePassengerDto) {
        Passenger passenger = getPassengerById(id);

        if (updatePassengerDto.email() != null
                && passengerRepository.existsByEmailAndIdNot(updatePassengerDto.email(), id)) {
            throw new ExistingPassengerException("Passenger with email " + updatePassengerDto.email() + " already exists.");
        }

        if (updatePassengerDto.firstName() != null) {
            passenger.setFirstName(updatePassengerDto.firstName());
        }
        if (updatePassengerDto.lastName() != null) {
            passenger.setLastName(updatePassengerDto.lastName());
        }
        if (updatePassengerDto.email() != null) {
            passenger.setEmail(updatePassengerDto.email());
        }
        if (updatePassengerDto.phoneNumber() != null) {
            passenger.setPhoneNumber(updatePassengerDto.phoneNumber());
        }

        return passenger;
    }

    public void deletePassengerById(Long id) {
        if (!passengerRepository.existsById(id)) {
            throw new PassengerNotFoundException("Passenger not found with id: " + id);
        }
        passengerRepository.deleteById(id);
    }
}
