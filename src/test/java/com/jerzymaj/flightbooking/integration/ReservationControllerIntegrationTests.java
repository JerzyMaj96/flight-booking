package com.jerzymaj.flightbooking.integration;

import com.jayway.jsonpath.JsonPath;
import com.jerzymaj.flightbooking.configuration.ApiRoutes;
import com.jerzymaj.flightbooking.notification.NotificationSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class ReservationControllerIntegrationTests {

    private static final String RESERVATIONS_URL = ApiRoutes.BASE_API + "/reservations";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NotificationSender notificationSender;

    private Integer passengerId;
    private Integer flightId;

    @BeforeEach
    public void setup() throws Exception {
        String passengerResponse = mockMvc.perform(post(ApiRoutes.BASE_API + "/passengers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "John",
                                  "lastName": "Doe",
                                  "email": "john.doe@example.com",
                                  "phoneNumber": "+48123456789"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        passengerId = JsonPath.read(passengerResponse, "$.id");

        String flightResponse = mockMvc.perform(post(ApiRoutes.BASE_API + "/flights")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "flightNumber": "LO123",
                                  "departurePlace": "Warsaw",
                                  "arrivalPlace": "London",
                                  "departureTime": "2030-12-20T08:00:00",
                                  "durationMinutes": 150,
                                  "tripType": "ONE_WAY"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        flightId = JsonPath.read(flightResponse, "$.id");
    }

    private String reservationJson(String seatNumber) {
        return """
                {
                  "flightId": %d,
                  "passengerId": %d,
                  "seatNumber": "%s"
                }
                """.formatted(flightId, passengerId, seatNumber);
    }

    @Test
    public void createReservation() throws Exception {
        mockMvc.perform(post(RESERVATIONS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reservationJson("12A")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reservationNumber").isString())
                .andExpect(jsonPath("$.flightNumber").value("LO123"))
                .andExpect(jsonPath("$.seatNumber").value("12A"))
                .andExpect(jsonPath("$.status").value("UPCOMING"));
    }

    @Test
    public void createReservation_SeatAlreadyTaken() throws Exception {
        mockMvc.perform(post(RESERVATIONS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reservationJson("12A")))
                .andExpect(status().isCreated());

        mockMvc.perform(post(RESERVATIONS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reservationJson("12A")))
                .andExpect(status().isConflict());
    }

    @Test
    public void createReservation_InvalidSeatNumber() throws Exception {
        mockMvc.perform(post(RESERVATIONS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reservationJson("banan")))
                .andExpect(status().isBadRequest());
    }
}
