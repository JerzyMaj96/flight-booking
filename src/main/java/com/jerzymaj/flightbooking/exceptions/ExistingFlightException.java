package com.jerzymaj.flightbooking.exceptions;

public class ExistingFlightException extends RuntimeException {
    public ExistingFlightException(String message) {
        super(message);
    }
}
