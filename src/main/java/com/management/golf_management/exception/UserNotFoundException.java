package com.management.golf_management.exception;

import lombok.Getter;

@Getter
public class UserNotFoundException extends RuntimeException {

    private final String errorCode;

    public UserNotFoundException(Long profileId) {
        super("User not found with id: " + profileId);
        this.errorCode = "USER_NOT_FOUND";
    }

    public UserNotFoundException(String message) {
        super(message);
        this.errorCode = "USER_NOT_FOUND";
    }
}
