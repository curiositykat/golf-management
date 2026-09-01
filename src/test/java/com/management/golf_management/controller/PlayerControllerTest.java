package com.management.golf_management.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.management.golf_management.exception.DuplicateRegistrationException;
import com.management.golf_management.exception.PlayerNotFoundException;
import com.management.golf_management.exception.UserNotFoundException;
import com.management.golf_management.model.request.PlayerRegisterRequest;
import com.management.golf_management.model.request.PlayerUpdateRequest;
import com.management.golf_management.model.response.PlayerRegisterResponse;
import com.management.golf_management.model.response.PlayerRegistrationResponse;
import com.management.golf_management.service.PlayerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.sql.Timestamp;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PlayerController.class)
class PlayerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PlayerService playerService;

    private PlayerRegisterRequest sampleRequest() {
        return new PlayerRegisterRequest(
                "John",
                "Doe",
                "john.doe@example.com",
                "+12345678901",
                null,
                "USA"
        );
    }

    @Test
    void registerPlayer_returnsCreated() throws Exception {
        PlayerRegisterRequest req = sampleRequest();

        PlayerRegistrationResponse resp = new PlayerRegistrationResponse(
                "Player registered successfully", new Timestamp(0));

        when(playerService.registerPlayer(any(PlayerRegisterRequest.class))).thenReturn(resp);

        mockMvc.perform(post("/golf-management/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(content().json(objectMapper.writeValueAsString(resp)));
    }

    @Test
    void registerPlayer_validationFails_returnsBadRequest() throws Exception {
        // missing required firstName (blank)
        PlayerRegisterRequest invalid = sampleRequest();
        invalid.setFirstName("");

        mockMvc.perform(post("/golf-management/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registerPlayer_nameLongerThan32Characters_returnsBadRequest() throws Exception {
        PlayerRegisterRequest invalid = sampleRequest();
        invalid.setFirstName("A".repeat(33));

        mockMvc.perform(post("/golf-management/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registerPlayer_serviceThrowsDuplicate_returnsConflict() throws Exception {
        PlayerRegisterRequest req = sampleRequest();

        doThrow(new DuplicateRegistrationException("Email already registered"))
                .when(playerService).registerPlayer(any(PlayerRegisterRequest.class));

        mockMvc.perform(post("/golf-management/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isConflict());
    }

    @Test
    void getPlayer_returnsOk() throws Exception {
        PlayerRegisterResponse response = new PlayerRegisterResponse();
        response.setId(1L);
        response.setFirstName("John");
        response.setLastName("Doe");
        response.setEmail("john.doe@example.com");
        response.setHandicap(new BigDecimal("10.0"));
        response.setState("CA");
        response.setCountry("USA");

        when(playerService.getPlayer("Doe", "john.doe@example.com")).thenReturn(response);

        mockMvc.perform(get("/golf-management/player")
                        .param("lastName", "Doe")
                        .param("email", "john.doe@example.com"))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(response)));
    }

    @Test
    void getPlayer_missingEmail_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/golf-management/player")
                        .param("lastName", "Doe"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getPlayer_lastNameLongerThan32Characters_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/golf-management/player")
                        .param("lastName", "A".repeat(33))
                        .param("email", "john.doe@example.com"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deletePlayer_returnsNoContent() throws Exception {
        mockMvc.perform(delete("/golf-management/player/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deletePlayer_missing_returnsNotFound() throws Exception {
        doThrow(new PlayerNotFoundException(1L)).when(playerService).deletePlayer(1L);

        mockMvc.perform(delete("/golf-management/player/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updatePlayer_returnsOk() throws Exception {
        PlayerUpdateRequest request = new PlayerUpdateRequest();
        request.setFirstName("Jane");
        request.setCountry("USA");
        PlayerRegisterResponse response = new PlayerRegisterResponse();
        response.setId(1L);
        response.setFirstName("Jane");
        response.setEmail("john.doe@example.com");

        when(playerService.updatePlayer(eq("Doe"), eq("john.doe@example.com"), any(PlayerUpdateRequest.class)))
                .thenReturn(response);

        mockMvc.perform(patch("/golf-management/player")
                        .param("lastName", "Doe")
                        .param("email", "john.doe@example.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(response)));
    }

    @Test
    void updatePlayer_missingLookupParameter_returnsBadRequest() throws Exception {
        mockMvc.perform(patch("/golf-management/player")
                        .param("email", "john.doe@example.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Jane\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updatePlayer_emptyRequest_returnsBadRequest() throws Exception {
        mockMvc.perform(patch("/golf-management/player")
                        .param("lastName", "Doe")
                        .param("email", "john.doe@example.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updatePlayer_nullField_returnsBadRequest() throws Exception {
        mockMvc.perform(patch("/golf-management/player")
                        .param("lastName", "Doe")
                        .param("email", "john.doe@example.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":null}"))
                .andExpect(status().isBadRequest());

    }

    @Test
    void updatePlayer_emptyStringFieldIsAccepted() throws Exception {
        PlayerRegisterResponse response = new PlayerRegisterResponse();
        response.setId(1L);
        when(playerService.updatePlayer(eq("Doe"), eq("john.doe@example.com"), any(PlayerUpdateRequest.class)))
                .thenReturn(response);

        mockMvc.perform(patch("/golf-management/player")
                        .param("lastName", "Doe")
                        .param("email", "john.doe@example.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"\",\"country\":\"USA\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void updatePlayer_firstNameLongerThan32Characters_returnsBadRequest() throws Exception {
        mockMvc.perform(patch("/golf-management/player")
                        .param("lastName", "Doe")
                        .param("email", "john.doe@example.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"" + "A".repeat(33) + "\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updatePlayer_missingPlayer_returnsNotFound() throws Exception {
        doThrow(new UserNotFoundException("User not found"))
                .when(playerService).updatePlayer(eq("Doe"), eq("missing@example.com"), any(PlayerUpdateRequest.class));

        mockMvc.perform(patch("/golf-management/player")
                        .param("lastName", "Doe")
                        .param("email", "missing@example.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"country\":\"USA\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updatePlayer_duplicateValue_returnsConflict() throws Exception {
        doThrow(new DuplicateRegistrationException("Email already registered"))
                .when(playerService).updatePlayer(eq("Doe"), eq("john.doe@example.com"), any(PlayerUpdateRequest.class));

        mockMvc.perform(patch("/golf-management/player")
                        .param("lastName", "Doe")
                        .param("email", "john.doe@example.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"jane.doe@example.com\"}"))
                .andExpect(status().isConflict());
    }

}

