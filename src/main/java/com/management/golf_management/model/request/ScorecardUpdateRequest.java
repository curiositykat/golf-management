package com.management.golf_management.model.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(name = "ScorecardUpdateRequest", description = "Non-null fields to apply to the latest round")
public class ScorecardUpdateRequest {

    @Positive
    private Integer par;

    @JsonFormat(pattern = "MM-dd-yyyy'T'HH:mm")
    @Schema(type = "string", pattern = "MM-dd-yyyy'T'HH:mm", example = "09-01-2026T14:30")
    private LocalDateTime datePlayed;

    @Positive
    private Integer strokes;

    @PositiveOrZero
    private Integer putts;

    @PositiveOrZero
    private Integer greensInRegulation;

    @PositiveOrZero
    private Integer fairwaysHit;

    @PositiveOrZero
    private Integer birdies;

    @PositiveOrZero
    private Integer pars;

    @PositiveOrZero
    private Integer bogeys;

    @PositiveOrZero
    private Integer doubleBogeys;

    @PositiveOrZero
    private Integer tripleBogeys;

    @Size(max = 500)
    private String others;

    @AssertTrue(message = "At least one non-null field must be supplied for update")
    @JsonIgnore
    @Schema(hidden = true)
    public boolean isUpdateRequested() {
        return par != null || datePlayed != null || strokes != null || putts != null
                || greensInRegulation != null || fairwaysHit != null || birdies != null
                || pars != null || bogeys != null || doubleBogeys != null || tripleBogeys != null
                || others != null;
    }
}
