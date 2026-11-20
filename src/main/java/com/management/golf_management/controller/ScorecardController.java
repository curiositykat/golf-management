package com.management.golf_management.controller;

import com.management.golf_management.model.request.ScorecardCreateRequest;
import com.management.golf_management.model.request.ScorecardUpdateRequest;
import com.management.golf_management.model.response.ErrorResponse;
import com.management.golf_management.model.response.ScorecardResponse;
import com.management.golf_management.service.ScorecardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(BaseController.GOLF_MANAGEMENT_BASE_PATH + "/scorecards")
@Validated
@Tag(name = "Scorecards", description = "Record, update, and retrieve player scorecards")
public class ScorecardController extends BaseController {

    private final ScorecardService scorecardService;

    public ScorecardController(ScorecardService scorecardService) {
        this.scorecardService = scorecardService;
    }

    @PostMapping("/players/{playerId}")
    @Operation(operationId = "postScores", summary = "Record a scorecard")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Scorecard recorded", content = @Content),
            @ApiResponse(responseCode = "400", description = "Request validation failed",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Player or course not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected server error",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> postScores(
            @Parameter(description = "Player identifier", example = "1", required = true)
            @PathVariable @Positive Integer playerId,
            @Valid @RequestBody ScorecardCreateRequest request
    ) {
        scorecardService.postScores(playerId, request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PatchMapping("/players/{playerId}/courses/{courseId}")
    @Operation(operationId = "updateScores", summary = "Update the player's latest scorecard at a course")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Scorecard updated", content = @Content),
            @ApiResponse(responseCode = "400", description = "Request validation failed",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Player, course, or scorecard not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected server error",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> updateScores(
            @Parameter(description = "Player identifier", example = "1", required = true)
            @PathVariable @Positive Integer playerId,
            @Parameter(description = "Course identifier", example = "10", required = true)
            @PathVariable @Positive Integer courseId,
            @Valid @RequestBody ScorecardUpdateRequest request
    ) {
        scorecardService.updateScores(playerId, courseId, request);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/players/{playerId}/courses/{courseId}")
    @Operation(operationId = "getScores", summary = "Get a player's scorecards for a course")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Scorecards returned",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = ScorecardResponse.class)))),
            @ApiResponse(responseCode = "400", description = "Request validation failed",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Player or course not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected server error",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<ScorecardResponse>> getScores(
            @Parameter(description = "Player identifier", example = "1", required = true)
            @PathVariable @Positive Integer playerId,
            @Parameter(description = "Course identifier", example = "10", required = true)
            @PathVariable @Positive Integer courseId
    ) {
        return ResponseEntity.ok(scorecardService.getScores(playerId, courseId));
    }
}
