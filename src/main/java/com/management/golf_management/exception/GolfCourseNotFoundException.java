package com.management.golf_management.exception;

import lombok.Getter;

@Getter
public class GolfCourseNotFoundException extends RuntimeException {

    private final String errorCode = "GOLF_COURSE_NOT_FOUND";

    public GolfCourseNotFoundException(Integer courseId) {
        super("Golf course not found with id: " + courseId);
    }
}
