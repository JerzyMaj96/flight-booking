package com.jerzymaj.flightbooking.controllers;

import com.jerzymaj.flightbooking.configuration.ApiRoutes;
import com.jerzymaj.flightbooking.dtos.CreateFlightDto;
import com.jerzymaj.flightbooking.dtos.FlightDto;
import com.jerzymaj.flightbooking.dtos.UpdateFlightDto;
import com.jerzymaj.flightbooking.mappers.FlightMapper;
import com.jerzymaj.flightbooking.services.FlightService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(ApiRoutes.BASE_API + "/flights")
@RequiredArgsConstructor
public class FlightController {

    private final FlightService flightService;

    @PostMapping
    public ResponseEntity<FlightDto> createFlight(@Valid @RequestBody CreateFlightDto createFlightDto) {

        FlightDto flightDto = FlightMapper.toDto(flightService.createFlight(createFlightDto));

        return ResponseEntity.created(URI.create(ApiRoutes.BASE_API + "/flights/" + flightDto.id())).body(flightDto);
    }

    @GetMapping
    public ResponseEntity<List<FlightDto>> retrieveAllFlights() {

        List<FlightDto> flightDtoList = flightService.getAllFlights().stream()
                .map(FlightMapper::toDto)
                .toList();

        return ResponseEntity.ok(flightDtoList);
    }

    @GetMapping("/{flightId}")
    public ResponseEntity<FlightDto> retrieveFlightById(@PathVariable("flightId") Long flightId) {

        return ResponseEntity.ok(FlightMapper.toDto(flightService.getFlightById(flightId)));
    }

    @PatchMapping("/{flightId}")
    public ResponseEntity<FlightDto> updateFlight(@PathVariable("flightId") Long flightId,
                                              @Valid @RequestBody UpdateFlightDto updateFlightDto) {

        return ResponseEntity.ok(FlightMapper.toDto(flightService.updateFlight(flightId, updateFlightDto)));
    }

    @DeleteMapping("/{flightId}")
    public ResponseEntity<Void> deleteFlight(@PathVariable("flightId") Long flightId) {

        flightService.deleteFlightById(flightId);

        return ResponseEntity.noContent().build();
    }
}
