package com.management.golf_management.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.management.golf_management.exception.ScorecardNotFoundException;
import com.management.golf_management.model.request.ScorecardCreateRequest;
import com.management.golf_management.model.request.ScorecardUpdateRequest;
import com.management.golf_management.model.response.ScorecardResponse;
import com.management.golf_management.service.ScorecardService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ScorecardController.class)
class ScorecardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ScorecardService scorecardService;

    @Test
    void postScores_validRequest_returnsCreatedWithoutBody() throws Exception {
        ScorecardCreateRequest request = createRequest();

        mockMvc.perform(post("/golf-management/scorecards/players/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().string(""));
    }

    @Test
    void postScores_missingCourse_returnsBadRequest() throws Exception {
        ScorecardCreateRequest request = createRequest();
        request.setCourseId(null);

        mockMvc.perform(post("/golf-management/scorecards/players/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void postScores_invalidTimestamp_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/golf-management/scorecards/players/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"courseId\":2,\"par\":72,\"datePlayed\":\"2026-09-01T14:30\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateScores_validRequest_returnsNoContent() throws Exception {
        ScorecardUpdateRequest request = new ScorecardUpdateRequest();
        request.setPutts(30);

        mockMvc.perform(patch("/golf-management/scorecards/players/1/courses/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    @Test
    void updateScores_emptyRequest_returnsBadRequest() throws Exception {
        mockMvc.perform(patch("/golf-management/scorecards/players/1/courses/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateScores_missingScorecard_returnsNotFound() throws Exception {
        ScorecardUpdateRequest request = new ScorecardUpdateRequest();
        request.setPutts(30);
        doThrow(new ScorecardNotFoundException(1, 2))
                .when(scorecardService).updateScores(any(), any(), any());

        mockMvc.perform(patch("/golf-management/scorecards/players/1/courses/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("SCORECARD_NOT_FOUND"));
    }

    @Test
    void getScores_multipleRounds_returnsList() throws Exception {
        ScorecardResponse response = new ScorecardResponse();
        response.setScorecardId(3);
        response.setPlayerId(1);
        response.setCourseId(2);
        response.setMatchHistoryId("0123456789abcdef0123456789abcdef");
        response.setDatePlayed(LocalDateTime.of(2026, 9, 1, 14, 30));
        when(scorecardService.getScores(1, 2)).thenReturn(List.of(response));

        mockMvc.perform(get("/golf-management/scorecards/players/1/courses/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].scorecardId").value(3))
                .andExpect(jsonPath("$[0].datePlayed").value("09-01-2026T14:30"));
    }

    @Test
    void getScores_noRounds_returnsEmptyList() throws Exception {
        when(scorecardService.getScores(1, 2)).thenReturn(List.of());

        mockMvc.perform(get("/golf-management/scorecards/players/1/courses/2"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void getScores_nonPositiveIdentifier_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/golf-management/scorecards/players/0/courses/2"))
                .andExpect(status().isBadRequest());
    }

    private ScorecardCreateRequest createRequest() {
        ScorecardCreateRequest request = new ScorecardCreateRequest();
        request.setCourseId(2);
        request.setPar(72);
        request.setDatePlayed(LocalDateTime.of(2026, 9, 1, 14, 30));
        request.setStrokes(85);
        return request;
    }
}
