package com.management.golf_management;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OpenApiDocumentationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void defaultApiDocs_areAvailableAsJsonAndYaml() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/v3/api-docs.yaml"))
                .andExpect(status().isOk());
    }

    @Test
    void apiDocs_containsCurrentPlayerContract() throws Exception {
        mockMvc.perform(get("/v3/api-docs/golf-management"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi", startsWith("3.")))
                .andExpect(jsonPath("$.info.title").value("Golf Management API"))
                .andExpect(jsonPath("$.paths['/golf-management/register'].post.operationId")
                        .value("registerPlayer"))
                .andExpect(jsonPath("$.paths['/golf-management/register'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/golf-management/register'].post.responses['400']").exists())
                .andExpect(jsonPath("$.paths['/golf-management/register'].post.responses['409']").exists())
                .andExpect(jsonPath("$.paths['/golf-management/player'].get.operationId")
                        .value("getPlayer"))
                .andExpect(jsonPath("$.paths['/golf-management/player'].get.responses['404']").exists())
                .andExpect(jsonPath("$.paths['/golf-management/player'].patch.operationId")
                        .value("updatePlayer"))
                .andExpect(jsonPath("$.paths['/golf-management/player'].patch.responses['200']").exists())
                .andExpect(jsonPath("$.paths['/golf-management/player'].patch.responses['400']").exists())
                .andExpect(jsonPath("$.paths['/golf-management/player'].patch.responses['404']").exists())
                .andExpect(jsonPath("$.paths['/golf-management/player'].patch.responses['409']").exists())
                .andExpect(jsonPath("$.paths['/golf-management/player/{playerId}'].delete.operationId")
                        .value("deletePlayer"))
                .andExpect(jsonPath("$.paths['/golf-management/player/{playerId}'].delete.responses['204']")
                        .exists())
                .andExpect(jsonPath("$.paths['/golf-management/scorecards/players/{playerId}'].post.operationId")
                        .value("postScores"))
                .andExpect(jsonPath("$.paths['/golf-management/scorecards/players/{playerId}'].post.responses['201']")
                        .exists())
                .andExpect(jsonPath("$.paths['/golf-management/scorecards/players/{playerId}'].post.responses['400']")
                        .exists())
                .andExpect(jsonPath("$.paths['/golf-management/scorecards/players/{playerId}'].post.responses['404']")
                        .exists())
                .andExpect(jsonPath("$.paths['/golf-management/scorecards/players/{playerId}/courses/{courseId}'].patch.operationId")
                        .value("updateScores"))
                .andExpect(jsonPath("$.paths['/golf-management/scorecards/players/{playerId}/courses/{courseId}'].patch.responses['204']")
                        .exists())
                .andExpect(jsonPath("$.paths['/golf-management/scorecards/players/{playerId}/courses/{courseId}'].get.operationId")
                        .value("getScores"))
                .andExpect(jsonPath("$.paths['/golf-management/scorecards/players/{playerId}/courses/{courseId}'].get.responses['200'].content['*/*'].schema.type")
                        .value("array"))
                .andExpect(jsonPath("$.components.schemas.PlayerRegisterRequest").exists())
                .andExpect(jsonPath("$.components.schemas.PlayerUpdateRequest").exists())
                .andExpect(jsonPath("$.components.schemas.PlayerRegisterResponse").exists())
                .andExpect(jsonPath("$.components.schemas.PlayerRegisterResponse.properties.handicap").exists())
                .andExpect(jsonPath("$.components.schemas.PlayerRegisterResponse.properties.state").exists())
                .andExpect(jsonPath("$.components.schemas.PlayerRegisterResponse.properties.country").exists())
                .andExpect(jsonPath("$.components.schemas.PlayerRegisterResponse.properties.message").doesNotExist())
                .andExpect(jsonPath("$.components.schemas.PlayerRegistrationResponse").exists())
                .andExpect(jsonPath("$.components.schemas.ScorecardCreateRequest").exists())
                .andExpect(jsonPath("$.components.schemas.ScorecardCreateRequest.required").isArray())
                .andExpect(jsonPath("$.components.schemas.ScorecardUpdateRequest").exists())
                .andExpect(jsonPath("$.components.schemas.ScorecardResponse").exists())
                .andExpect(jsonPath("$.components.schemas.ScorecardResponse.properties.netScore").exists())
                .andExpect(jsonPath("$.components.schemas.ScorecardResponse.properties.scoreRelativePar").exists())
                .andExpect(jsonPath("$.components.schemas.ErrorResponse").exists());
    }

    @Test
    void swaggerUi_isAvailable() throws Exception {
        mockMvc.perform(get("/swagger-ui.html"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "/swagger-ui/index.html"));
    }
}
