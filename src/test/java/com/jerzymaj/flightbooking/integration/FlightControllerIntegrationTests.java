package com.jerzymaj.flightbooking.integration;

import com.jerzymaj.flightbooking.configuration.ApiRoutes;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class FlightControllerIntegrationTests {

    private static final String FLIGHTS_URL = ApiRoutes.BASE_API + "/flights";

    private static final String VALID_FLIGHT_JSON = """
            {
              "flightNumber": "LO123",
              "departurePlace": "Warsaw",
              "arrivalPlace": "London",
              "departureTime": "2026-12-20T08:00:00",
              "durationMinutes": 150,
              "tripType": "ONE_WAY"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void createFlight() throws Exception {
        mockMvc.perform(post(FLIGHTS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_FLIGHT_JSON))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.flightNumber").value("LO123"))
                .andExpect(jsonPath("$.tripType").value("ONE_WAY"));
    }

    @Test
    public void createFlight_AlreadyExists() throws Exception {
        mockMvc.perform(post(FLIGHTS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_FLIGHT_JSON))
                .andExpect(status().isCreated());

        mockMvc.perform(post(FLIGHTS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_FLIGHT_JSON))
                .andExpect(status().isConflict());
    }

    @Test
    public void createFlight_InvalidDuration() throws Exception {
        String invalidFlightJson = """
                {
                  "flightNumber": "LO123",
                  "departurePlace": "Warsaw",
                  "arrivalPlace": "London",
                  "departureTime": "2026-12-20T08:00:00",
                  "durationMinutes": -10,
                  "tripType": "ONE_WAY"
                }
                """;

        mockMvc.perform(post(FLIGHTS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidFlightJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void retrieveFlightById_NotFound() throws Exception {
        mockMvc.perform(get(FLIGHTS_URL + "/999999"))
                .andExpect(status().isNotFound());
    }
}
