package com.management.golf_management.model.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(name = "ScorecardResponse", description = "A recorded golf round")
public class ScorecardResponse {
    private Integer scorecardId;
    private Integer playerId;
    private Integer courseId;
    private String matchHistoryId;
    private Integer par;
    private Integer strokes;
    private Integer netScore;
    private Integer putts;
    private Integer greensInRegulation;
    private Integer fairwaysHit;
    private Integer birdies;
    private Integer pars;
    private Integer bogeys;
    private Integer doubleBogeys;
    private Integer tripleBogeys;
    private String others;
    private Integer scoreRelativePar;

    @JsonFormat(pattern = "MM-dd-yyyy'T'HH:mm")
    @Schema(type = "string", pattern = "MM-dd-yyyy'T'HH:mm", example = "09-01-2026T14:30")
    private LocalDateTime datePlayed;
}
