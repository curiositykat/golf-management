package com.management.golf_management.model.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "PlayerRegistrationResponse", description = "Successful player registration result")
public class PlayerRegistrationResponse {
    @Schema(description = "Result message", example = "Player registered successfully")
    private String message;

    @Schema(description = "Registration timestamp", type = "string", format = "date-time",
            example = "2026-08-03T20:25:58Z")
    private Timestamp registeredAt;
}
