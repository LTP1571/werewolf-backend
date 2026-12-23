package com.ltp.werewolf.exception;

public class GameRoleNotFoundException extends RuntimeException {
    public GameRoleNotFoundException(String message) {
        super(message);
    }
}
