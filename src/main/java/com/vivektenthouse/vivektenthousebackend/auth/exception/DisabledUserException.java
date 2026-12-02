package com.vivektenthouse.vivektenthousebackend.auth.exception;

public class DisabledUserException extends RuntimeException {

    public DisabledUserException(String message) {
        super(message);
    }
}
