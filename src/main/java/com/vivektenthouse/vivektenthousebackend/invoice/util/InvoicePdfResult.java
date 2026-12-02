package com.vivektenthouse.vivektenthousebackend.invoice.util;

public class InvoicePdfResult {

    private final String fileName;
    private final byte[] content;

    public InvoicePdfResult(String fileName, byte[] content) {
        this.fileName = fileName;
        this.content = content;
    }

    public String getFileName() {
        return fileName;
    }

    public byte[] getContent() {
        return content;
    }
}
