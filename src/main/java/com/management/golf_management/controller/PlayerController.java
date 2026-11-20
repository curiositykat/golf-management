package com.management.golf_management.controller;

import com.management.golf_management.model.response.ErrorResponse;
import com.management.golf_management.model.request.PlayerRegisterRequest;
import com.management.golf_management.model.request.PlayerUpdateRequest;
import com.management.golf_management.model.response.PlayerRegisterResponse;
import com.management.golf_management.model.response.PlayerRegistrationResponse;
import com.management.golf_management.service.PlayerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(BaseController.GOLF_MANAGEMENT_BASE_PATH)
@Validated
@Tag(name = "Players", description = "Register, find, and remove golf players")
public class PlayerController extends BaseController {

    private final PlayerService playerService;

    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @PostMapping("/register")
    @Operation(
            operationId = "registerPlayer",
            summary = "Register a player",
            description = "Creates a player after validating the registration details and uniqueness constraints."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Player registered",
                    content = @Content(schema = @Schema(implementation = PlayerRegistrationResponse.class))),
            @ApiResponse(responseCode = "400", description = "Request validation failed",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Email or phone is already registered",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected server error",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<PlayerRegistrationResponse> registerPlayer(
            @Valid @RequestBody PlayerRegisterRequest request){
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(playerService.registerPlayer(request));
    }

    @GetMapping("/player")
    @Operation(
            operationId = "getPlayer",
            summary = "Find a player",
            description = "Finds a registered player by last name and email address."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Player found",
                    content = @Content(schema = @Schema(implementation = PlayerRegisterResponse.class))),
            @ApiResponse(responseCode = "400", description = "Required query parameter is missing or blank",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Player not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected server error",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<PlayerRegisterResponse> getPlayer(
            @Parameter(description = "Player's last name", example = "Doe", required = true)
            @RequestParam("lastName") @NotBlank(message = "Last name is required") @Size(max = 32, message = "Last name must not exceed 32 characters") String lastName,
            @Parameter(description = "Player's email address", example = "john.doe@example.com", required = true)
            @RequestParam("email") @NotBlank(message = "Email is required") String email) {
        return ResponseEntity.ok(playerService.getPlayer(lastName, email));
    }

    @PatchMapping("/player")
    @Operation(
            operationId = "updatePlayer",
            summary = "Update a player",
            description = "Updates one or more player fields using the original last name and email address. Last name cannot be updated."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Player updated",
                    content = @Content(schema = @Schema(implementation = PlayerRegisterResponse.class))),
            @ApiResponse(responseCode = "400", description = "Lookup parameters are missing or the update request is invalid",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Player not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Updated email or phone is already registered",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected server error",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<PlayerRegisterResponse> updatePlayer(
            @Parameter(description = "Original player last name", example = "Doe", required = true)
            @RequestParam("lastName") @NotBlank(message = "Last name is required") @Size(max = 32, message = "Last name must not exceed 32 characters") String lastName,
            @Parameter(description = "Original player email address", example = "john.doe@example.com", required = true)
            @RequestParam("email") @NotBlank(message = "Email is required") @Email(message = "Email should be valid") String email,
            @Valid @RequestBody PlayerUpdateRequest request) {
        return ResponseEntity.ok(playerService.updatePlayer(lastName, email, request));
    }

    @DeleteMapping("/player/{playerId}")
    @Operation(
            operationId = "deletePlayer",
            summary = "Delete a player",
            description = "Deletes a registered player by identifier."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Player deleted", content = @Content),
            @ApiResponse(responseCode = "404", description = "Player not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected server error",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> deletePlayer(
            @Parameter(description = "Player identifier", example = "1", required = true)
            @PathVariable Integer playerId) {
        playerService.deletePlayer(playerId);
        return ResponseEntity.noContent().build();
    }
}
