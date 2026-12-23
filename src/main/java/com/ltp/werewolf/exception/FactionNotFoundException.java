package com.ltp.werewolf.exception;

public class FactionNotFoundException extends RuntimeException {
    public FactionNotFoundException(String message) {
        super(message);
    }
}
