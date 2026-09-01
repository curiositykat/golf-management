package com.management.golf_management.exception;

import lombok.Getter;

@Getter
public class DuplicateRegistrationException extends RuntimeException {

    private final String errorCode;

    public DuplicateRegistrationException(String message) {
        super(message);
        this.errorCode = "DUPLICATE_REGISTRATION";
    }
}