package com.management.golf_management.model.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(name = "ScorecardCreateRequest", description = "Course, round, and optional score details")
public class ScorecardCreateRequest {

    @NotNull
    @Positive
    @Schema(example = "10")
    private Integer courseId;

    @NotNull
    @Positive
    @Schema(example = "72")
    private Integer par;

    @NotNull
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
}
