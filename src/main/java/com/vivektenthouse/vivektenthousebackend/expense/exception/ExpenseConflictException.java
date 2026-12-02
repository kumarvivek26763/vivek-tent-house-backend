package com.vivektenthouse.vivektenthousebackend.expense.exception;

public class ExpenseConflictException extends RuntimeException {

    public ExpenseConflictException(String message) {
        super(message);
    }
}
