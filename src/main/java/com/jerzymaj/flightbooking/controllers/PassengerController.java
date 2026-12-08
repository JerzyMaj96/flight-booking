package com.jerzymaj.flightbooking.controllers;

import com.jerzymaj.flightbooking.configuration.ApiRoutes;
import com.jerzymaj.flightbooking.dtos.CreatePassengerDto;
import com.jerzymaj.flightbooking.dtos.PassengerDto;
import com.jerzymaj.flightbooking.dtos.UpdatePassengerDto;
import com.jerzymaj.flightbooking.mappers.PassengerMapper;
import com.jerzymaj.flightbooking.services.PassengerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(ApiRoutes.BASE_API + "/passengers")
@RequiredArgsConstructor
public class PassengerController {

    private final PassengerService passengerService;

    @PostMapping
    public ResponseEntity<PassengerDto> createPassenger(@Valid @RequestBody CreatePassengerDto createPassengerDto) {

        PassengerDto passengerDto = PassengerMapper.toDto(passengerService.createPassenger(createPassengerDto));

        return ResponseEntity.created(URI.create(ApiRoutes.BASE_API + "/passengers/" + passengerDto.id())).body(passengerDto);
    }

    @GetMapping
    public ResponseEntity<List<PassengerDto>> retrieveAllPassengers() {

        List<PassengerDto> passengerDtoList = passengerService.getAllPassengers().stream()
                .map(PassengerMapper::toDto)
                .toList();

        return ResponseEntity.ok(passengerDtoList);
    }

    @GetMapping("/{passengerId}")
    public ResponseEntity<PassengerDto> retrievePassengerById(@PathVariable("passengerId") Long passengerId) {

        return ResponseEntity.ok(PassengerMapper.toDto(passengerService.getPassengerById(passengerId)));
    }

    @PatchMapping("/{passengerId}")
    public ResponseEntity<PassengerDto> updatePassenger(@PathVariable("passengerId") Long passengerId,
                                              @Valid @RequestBody UpdatePassengerDto updatePassengerDto) {

        return ResponseEntity.ok(PassengerMapper.toDto(passengerService.updatePassenger(passengerId, updatePassengerDto)));
    }

    @DeleteMapping("/{passengerId}")
    public ResponseEntity<Void> deletePassenger(@PathVariable("passengerId") Long passengerId) {

        passengerService.deletePassengerById(passengerId);

        return ResponseEntity.noContent().build();
    }
}
