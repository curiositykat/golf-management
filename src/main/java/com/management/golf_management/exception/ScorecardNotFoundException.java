package com.management.golf_management.exception;

import lombok.Getter;

@Getter
public class ScorecardNotFoundException extends RuntimeException {

    private final String errorCode = "SCORECARD_NOT_FOUND";

    public ScorecardNotFoundException(Integer playerId, Integer courseId) {
        super("Scorecard not found for player " + playerId + " and course " + courseId);
    }
}
