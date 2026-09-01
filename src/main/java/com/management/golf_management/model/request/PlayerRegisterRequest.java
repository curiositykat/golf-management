package com.management.golf_management.model.request;

import com.management.golf_management.utils.DatabaseEnums;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

// PlayerRegisterRequest.java
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "PlayerRegisterRequest", description = "Information required to register a golf player")
public class PlayerRegisterRequest {
    @Schema(description = "Player's first name", example = "John")
    @NotBlank(message = "First name is required")
    @Length(min = 2, max = 32)
    private String firstName;

    @Schema(description = "Player's last name", example = "Doe")
    @NotBlank(message = "Last name is required")
    @Length(min = 2, max = 32)
    private String lastName;

    @Schema(description = "Unique email address", example = "john.doe@example.com")
    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    @Size(max = 100)
    private String email;

    @Schema(description = "Unique phone number with optional leading plus sign", example = "+12345678901")
    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "^[+]?[0-9]{10,}$", message = "Phone should be valid")
    private String phone;

    @Schema(description = "Player's gender", example = "OTHER")
    private DatabaseEnums.Gender gender;

    @Schema(description = "Country of residence", example = "USA")
    @Size(max = 50)
    private String country;
}
