package com.jerzymaj.flightbooking.unit;

import com.jerzymaj.flightbooking.dtos.CreatePassengerDto;
import com.jerzymaj.flightbooking.dtos.UpdatePassengerDto;
import com.jerzymaj.flightbooking.exceptions.ExistingPassengerException;
import com.jerzymaj.flightbooking.exceptions.PassengerNotFoundException;
import com.jerzymaj.flightbooking.models.Passenger;
import com.jerzymaj.flightbooking.repos.PassengerRepository;
import com.jerzymaj.flightbooking.services.PassengerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
public class PassengerServiceUnitTests {

    @Mock
    private PassengerRepository passengerRepository;

    @InjectMocks
    private PassengerService passengerService;

    private Passenger testPassenger;
    private CreatePassengerDto createPassengerDto;

    @BeforeEach
    public void setUp() {
        createPassengerDto = CreatePassengerDto.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phoneNumber("+48123456789")
                .build();

        testPassenger = Passenger.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phoneNumber("+48123456789")
                .build();
    }

    @Test
    public void testCreatePassenger_IfSuccess() {

        when(passengerRepository.save(any(Passenger.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Passenger actualResult = passengerService.createPassenger(createPassengerDto);

        assertEquals(createPassengerDto.firstName(), actualResult.getFirstName());
        assertEquals(createPassengerDto.lastName(), actualResult.getLastName());
        assertEquals(createPassengerDto.email(), actualResult.getEmail());
        assertEquals(createPassengerDto.phoneNumber(), actualResult.getPhoneNumber());
    }

    @Test
    public void testCreatePassenger_IfEmailAlreadyExists() {

        when(passengerRepository.existsByEmail(createPassengerDto.email())).thenReturn(true);

        assertThrows(ExistingPassengerException.class, () -> passengerService.createPassenger(createPassengerDto));

        verify(passengerRepository, never()).save(any());
    }

    @Test
    public void testGetAllPassengers_IfSuccess() {

        when(passengerRepository.findAll()).thenReturn(List.of(testPassenger));

        List<Passenger> actualResult = passengerService.getAllPassengers();

        assertEquals(1, actualResult.size());
        assertEquals(testPassenger, actualResult.getFirst());
    }

    @Test
    public void testGetPassengerById_IfSuccess() {

        when(passengerRepository.findById(testPassenger.getId())).thenReturn(Optional.of(testPassenger));

        Passenger actualResult = passengerService.getPassengerById(testPassenger.getId());

        assertEquals(testPassenger, actualResult);
    }

    @Test
    public void testGetPassengerById_IfNotFound() {

        when(passengerRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(PassengerNotFoundException.class, () -> passengerService.getPassengerById(99L));
    }

    @Test
    public void testUpdatePassenger_IfSuccess() {

        UpdatePassengerDto updatePassengerDto = UpdatePassengerDto.builder()
                .firstName("Jane")
                .lastName("Smith")
                .email("jane.smith@example.com")
                .phoneNumber("+48123456780")
                .build();

        when(passengerRepository.findById(testPassenger.getId())).thenReturn(Optional.of(testPassenger));
        when(passengerRepository.existsByEmailAndIdNot(updatePassengerDto.email(), testPassenger.getId())).thenReturn(false);

        Passenger updatedPassenger = passengerService.updatePassenger(testPassenger.getId(), updatePassengerDto);

        assertEquals("Jane", updatedPassenger.getFirstName());
        assertEquals("Smith", updatedPassenger.getLastName());
        assertEquals("jane.smith@example.com", updatedPassenger.getEmail());
        assertEquals("+48123456780", updatedPassenger.getPhoneNumber());
    }

    @Test
    public void testUpdatePassenger_IfEmailTakenByAnotherPassenger() {

        UpdatePassengerDto updatePassengerDto = UpdatePassengerDto.builder()
                .email("alice.johnson@example.com")
                .build();

        when(passengerRepository.findById(testPassenger.getId())).thenReturn(Optional.of(testPassenger));
        when(passengerRepository.existsByEmailAndIdNot(updatePassengerDto.email(), testPassenger.getId())).thenReturn(true);

        assertThrows(ExistingPassengerException.class,
                () -> passengerService.updatePassenger(testPassenger.getId(), updatePassengerDto));

        assertEquals("john.doe@example.com", testPassenger.getEmail());
    }

    @Test
    public void testDeletePassenger_IfSuccess() {

        when(passengerRepository.existsById(testPassenger.getId())).thenReturn(true);

        passengerService.deletePassengerById(testPassenger.getId());

        verify(passengerRepository).deleteById(testPassenger.getId());
    }

    @Test
    public void testDeletePassenger_IfNotFound() {

        when(passengerRepository.existsById(anyLong())).thenReturn(false);

        assertThrows(PassengerNotFoundException.class, () -> passengerService.deletePassengerById(99L));

        verify(passengerRepository, never()).deleteById(anyLong());
    }
}
