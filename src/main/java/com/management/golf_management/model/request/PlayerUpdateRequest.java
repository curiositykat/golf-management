package com.management.golf_management.model.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import com.management.golf_management.utils.DatabaseEnums;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "PlayerUpdateRequest", description = "One or more player fields to update. Last name cannot be changed.")
public class PlayerUpdateRequest {

    @JsonSetter(nulls = Nulls.FAIL)
    @Size(max = 32)
    private String firstName;

    @JsonSetter(nulls = Nulls.FAIL)
    @Email(message = "Email should be valid")
    @Size(max = 100)
    private String email;

    @JsonSetter(nulls = Nulls.FAIL)
    @Pattern(regexp = "^$|^[+]?[0-9]{10,}$", message = "Phone should be valid")
    private String phone;


    @JsonSetter(nulls = Nulls.FAIL)
    private DatabaseEnums.SkillLevel skillLevel;

    @JsonSetter(nulls = Nulls.FAIL)
    @DecimalMin(value = "-10.0", message = "Handicap must be >= -10.0")
    @DecimalMax(value = "54.0", message = "Handicap must be <= 54.0")
    private BigDecimal handicap;

    @JsonSetter(nulls = Nulls.FAIL)
    private DatabaseEnums.Gender gender;

    @JsonSetter(nulls = Nulls.FAIL)
    @Min(value = 5, message = "Age must be realistic")
    @Max(value = 120, message = "Age must be realistic")
    private Integer age;

    @JsonSetter(nulls = Nulls.FAIL)
    @Size(max = 50)
    private String state;

    @JsonSetter(nulls = Nulls.FAIL)
    @Size(max = 50)
    private String country;

    @AssertTrue(message = "At least one field must be supplied for update")
    @JsonIgnore
    @Schema(hidden = true)
    public boolean isUpdateRequested() {
        return hasText(firstName) || hasText(email) || hasText(phone) || skillLevel != null
                || handicap != null || gender != null || age != null || hasText(state) || hasText(country);
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
