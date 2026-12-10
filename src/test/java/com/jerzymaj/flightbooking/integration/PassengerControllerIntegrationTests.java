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
public class PassengerControllerIntegrationTests {

    private static final String PASSENGERS_URL = ApiRoutes.BASE_API + "/passengers";

    private static final String VALID_PASSENGER_JSON = """
            {
              "firstName": "John",
              "lastName": "Doe",
              "email": "john.doe@example.com",
              "phoneNumber": "+48123456789"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void createPassenger() throws Exception {
        mockMvc.perform(post(PASSENGERS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_PASSENGER_JSON))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.email").value("john.doe@example.com"));
    }

    @Test
    public void createPassenger_EmailAlreadyExists() throws Exception {
        mockMvc.perform(post(PASSENGERS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_PASSENGER_JSON))
                .andExpect(status().isCreated());

        mockMvc.perform(post(PASSENGERS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_PASSENGER_JSON))
                .andExpect(status().isConflict());
    }

    @Test
    public void createPassenger_InvalidPhoneNumber() throws Exception {
        String invalidPassengerJson = """
                {
                  "firstName": "John",
                  "lastName": "Doe",
                  "email": "john.doe@example.com",
                  "phoneNumber": "123"
                }
                """;

        mockMvc.perform(post(PASSENGERS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPassengerJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void retrievePassengerById_NotFound() throws Exception {
        mockMvc.perform(get(PASSENGERS_URL + "/999999"))
                .andExpect(status().isNotFound());
    }
}
