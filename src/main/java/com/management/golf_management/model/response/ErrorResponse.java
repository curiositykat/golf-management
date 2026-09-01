package com.management.golf_management.model.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@Schema(name = "ErrorResponse", description = "Standard API error response")
public class ErrorResponse {
    @Schema(description = "Stable application error code", example = "REQUEST_VALIDATION_ERROR")
    private String errorCode;
    @Schema(description = "Human-readable error message", example = "Request validation failed")
    private String message;
    @Schema(description = "HTTP status code", example = "400")
    private int status;
    @Schema(description = "Time at which the error occurred", example = "2026-08-03T20:25:58")
    private LocalDateTime timestamp;
    @Schema(description = "Request path", example = "/golf-management/register")
    private String path;
    @Schema(description = "Validation messages keyed by request field")
    private Map<String, String> fieldErrors;
}
