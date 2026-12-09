package com.jerzymaj.flightbooking.controllers;

import com.jerzymaj.flightbooking.configuration.ApiRoutes;
import com.jerzymaj.flightbooking.dtos.CreateReservationDto;
import com.jerzymaj.flightbooking.dtos.ReservationDto;
import com.jerzymaj.flightbooking.dtos.UpdateReservationDto;
import com.jerzymaj.flightbooking.mappers.ReservationMapper;
import com.jerzymaj.flightbooking.services.ReservationService;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(ApiRoutes.BASE_API + "/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping
    public ResponseEntity<ReservationDto> createReservation(@Valid @RequestBody CreateReservationDto createReservationDto)
            throws MessagingException {

        ReservationDto reservationDto = ReservationMapper.toDto(reservationService.createReservation(createReservationDto));

        return ResponseEntity.created(URI.create(ApiRoutes.BASE_API + "/reservations/" + reservationDto.id()))
                .body(reservationDto);
    }

    @GetMapping
    public ResponseEntity<List<ReservationDto>> retrieveAllReservations() {

        List<ReservationDto> reservationDtoList = reservationService.getAllReservations().stream()
                .map(ReservationMapper::toDto)
                .toList();

        return ResponseEntity.ok(reservationDtoList);
    }

    @GetMapping("/{reservationId}")
    public ResponseEntity<ReservationDto> retrieveReservationById(@PathVariable("reservationId") Long reservationId) {

        return ResponseEntity.ok(ReservationMapper.toDto(reservationService.getReservationById(reservationId)));
    }

    @PatchMapping("/{reservationId}")
    public ResponseEntity<ReservationDto> updateReservation(@PathVariable("reservationId") Long reservationId,
                                                            @Valid @RequestBody UpdateReservationDto updateReservationDto) {

        return ResponseEntity.ok(ReservationMapper.toDto(
                reservationService.updateReservation(reservationId, updateReservationDto)));
    }

    @DeleteMapping("/{reservationId}")
    public ResponseEntity<Void> deleteReservation(@PathVariable("reservationId") Long reservationId) {

        reservationService.deleteReservationById(reservationId);

        return ResponseEntity.noContent().build();
    }
}
