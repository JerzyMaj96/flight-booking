package com.jerzymaj.flightbooking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class FlightBookingApplication {

    static void main(String[] args) {
        SpringApplication.run(FlightBookingApplication.class, args);
    }
}
