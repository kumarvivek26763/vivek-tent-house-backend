package com.vivektenthouse.vivektenthousebackend.inventory.exception;

public class InvalidInventoryRequestException extends RuntimeException {

    public InvalidInventoryRequestException(String message) {
        super(message);
    }
}
