package com.management.golf_management.model.response;

import com.management.golf_management.utils.DatabaseEnums;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.sql.Timestamp;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "PlayerRegisterResponse", description = "Player details")
public class PlayerRegisterResponse {
    @Schema(description = "Player identifier", example = "1")
    private Long id;
    @Schema(description = "Player's first name", example = "John")
    private String firstName;
    @Schema(description = "Player's last name", example = "Doe")
    private String lastName;
    @Schema(description = "Player's email address", example = "john.doe@example.com")
    private String email;
    @Schema(description = "Player's golf skill level", example = "BEGINNER")
    private DatabaseEnums.SkillLevel skillLevel;
    @Schema(description = "Golf handicap index", example = "10.0")
    private BigDecimal handicap;
    @Schema(description = "State or region of residence", example = "CA")
    private String state;
    @Schema(description = "Country of residence", example = "USA")
    private String country;
    @Schema(description = "Registration timestamp", type = "string", format = "date-time",
            example = "2026-08-03T20:25:58Z")
    private Timestamp registeredAt;
}
