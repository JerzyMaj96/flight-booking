package com.jerzymaj.flightbooking.exceptions;

public class ExistingReservationException extends RuntimeException {
    public ExistingReservationException(String message) {
        super(message);
    }
}
