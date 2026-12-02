package com.vivektenthouse.vivektenthousebackend.expense.exception;

public class InvalidExpenseStatusTransitionException extends ExpenseConflictException {

    public InvalidExpenseStatusTransitionException(String message) {
        super(message);
    }
}
