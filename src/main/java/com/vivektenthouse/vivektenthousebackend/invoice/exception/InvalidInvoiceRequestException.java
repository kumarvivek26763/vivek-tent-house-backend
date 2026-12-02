package com.vivektenthouse.vivektenthousebackend.invoice.exception;

public class InvalidInvoiceRequestException extends RuntimeException {

    public InvalidInvoiceRequestException(String message) {
        super(message);
    }
}
