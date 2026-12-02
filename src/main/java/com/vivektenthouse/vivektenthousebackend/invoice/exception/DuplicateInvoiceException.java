package com.vivektenthouse.vivektenthousebackend.invoice.exception;

public class DuplicateInvoiceException extends RuntimeException {

    public DuplicateInvoiceException(String message) {
        super(message);
    }
}
