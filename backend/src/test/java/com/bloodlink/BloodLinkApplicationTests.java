package com.bloodlink;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class BloodLinkApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static String donorToken;
    private static String uniqueEmail = "donor_" + UUID.randomUUID().toString().substring(0, 8) + "@example.com";

    @Test
    @Order(1)
    void contextLoads() {
    }

    @Test
    @Order(2)
    void healthEndpointReturnsUp() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("BloodLink API"));
    }

    @Test
    @Order(3)
    void unauthenticatedAccessToProtectedEndpointReturns401() throws Exception {
        mockMvc.perform(get("/api/donor-profile/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"));
    }

    @Test
    @Order(4)
    void userRegistrationSucceedsAndSanitizesAdminRole() throws Exception {
        Map<String, Object> registerPayload = Map.of(
                "fullName", "John Donor",
                "email", uniqueEmail,
                "password", "secret123",
                "role", "ROLE_ADMIN" // Public registration attempt to claim admin
        );

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerPayload)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.user.email").value(uniqueEmail))
                .andExpect(jsonPath("$.user.role").value("ROLE_DONOR")) // Sanitized to ROLE_DONOR
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        donorToken = json.get("token").asText();
        assertNotNull(donorToken);
    }

    @Test
    @Order(5)
    void duplicateEmailRegistrationFails() throws Exception {
        Map<String, Object> duplicatePayload = Map.of(
                "fullName", "Impostor Donor",
                "email", uniqueEmail,
                "password", "anotherSecret123"
        );

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicatePayload)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Email address is already in use."));
    }

    @Test
    @Order(6)
    void loginWithInvalidCredentialsFailsWith401() throws Exception {
        Map<String, String> invalidLogin = Map.of(
                "email", uniqueEmail,
                "password", "wrongPassword!"
        );

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidLogin)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }

    @Test
    @Order(7)
    void loginWithValidCredentialsSucceeds() throws Exception {
        Map<String, String> validLogin = Map.of(
                "email", uniqueEmail,
                "password", "secret123"
        );

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validLogin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.user.email").value(uniqueEmail));
    }

    @Test
    @Order(8)
    void getCurrentUserWithTokenSucceeds() throws Exception {
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + donorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(uniqueEmail))
                .andExpect(jsonPath("$.fullName").value("John Donor"));
    }

    @Test
    @Order(9)
    void createAndGetDonorProfileSucceeds() throws Exception {
        // Initial profile fetch returns 404 Not Found before creation
        mockMvc.perform(get("/api/donor-profile/me")
                        .header("Authorization", "Bearer " + donorToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.exists").value(false));

        // Create profile
        Map<String, Object> profilePayload = Map.of(
                "bloodGroup", "O+",
                "city", "Bangalore",
                "area", "Koramangala",
                "phone", "+919876543210",
                "availability", true,
                "contactConsent", true
        );

        mockMvc.perform(post("/api/donor-profile")
                        .header("Authorization", "Bearer " + donorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(profilePayload)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.bloodGroup").value("O+"))
                .andExpect(jsonPath("$.city").value("Bangalore"))
                .andExpect(jsonPath("$.area").value("Koramangala"))
                .andExpect(jsonPath("$.phone").value("+919876543210"))
                .andExpect(jsonPath("$.availability").value(true));

        // Fetch profile
        mockMvc.perform(get("/api/donor-profile/me")
                        .header("Authorization", "Bearer " + donorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bloodGroup").value("O+"))
                .andExpect(jsonPath("$.city").value("Bangalore"));
    }

    @Test
    @Order(10)
    void duplicateDonorProfileCreationFailsWithConflict() throws Exception {
        Map<String, Object> duplicateProfilePayload = Map.of(
                "bloodGroup", "A+",
                "city", "Bangalore",
                "area", "Indiranagar",
                "phone", "+919876543211"
        );

        mockMvc.perform(post("/api/donor-profile")
                        .header("Authorization", "Bearer " + donorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicateProfilePayload)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Conflict"));
    }

    @Test
    @Order(11)
    void updateDonorProfileAndAvailabilitySucceeds() throws Exception {
        // Update availability toggle
        Map<String, Object> togglePayload = Map.of(
                "availability", false
        );

        mockMvc.perform(patch("/api/donor-profile/availability")
                        .header("Authorization", "Bearer " + donorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(togglePayload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.availability").value(false));

        // Put full profile update
        Map<String, Object> updatePayload = Map.of(
                "bloodGroup", "O+",
                "city", "Bangalore",
                "area", "HSR Layout",
                "phone", "+919876543210",
                "availability", true,
                "contactConsent", true
        );

        mockMvc.perform(put("/api/donor-profile")
                        .header("Authorization", "Bearer " + donorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatePayload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.area").value("HSR Layout"))
                .andExpect(jsonPath("$.availability").value(true));
    }
}
