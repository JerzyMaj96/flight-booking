package com.jerzymaj.flightbooking.exceptions;

public class ExistingPassengerException extends RuntimeException {
    public ExistingPassengerException(String message) {
        super(message);
    }
}
