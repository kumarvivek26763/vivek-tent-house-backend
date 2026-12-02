package com.vivektenthouse.vivektenthousebackend.expense.exception;

public class InvalidExpenseRequestException extends RuntimeException {

    public InvalidExpenseRequestException(String message) {
        super(message);
    }
}
