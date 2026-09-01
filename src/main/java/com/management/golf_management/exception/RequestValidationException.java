package com.management.golf_management.exception;

import lombok.Getter;

@Getter
public class RequestValidationException extends RuntimeException {

    private final String errorCode;

    public RequestValidationException() {
        super("One or more fields are missing with the request");
        this.errorCode = "REQUEST_VALIDATION_ERROR";
    }
}
