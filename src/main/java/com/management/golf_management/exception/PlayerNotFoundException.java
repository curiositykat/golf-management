package com.management.golf_management.exception;

import lombok.Getter;

@Getter
public class PlayerNotFoundException extends RuntimeException {

    private final String errorCode;

    public PlayerNotFoundException(Integer playerId) {
        super("Player not found with id: " + playerId);
        this.errorCode = "PLAYER_NOT_FOUND";
    }
}
