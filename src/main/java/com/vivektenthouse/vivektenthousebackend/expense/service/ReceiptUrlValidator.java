package com.vivektenthouse.vivektenthousebackend.expense.service;

import com.vivektenthouse.vivektenthousebackend.expense.exception.InvalidExpenseRequestException;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;

public final class ReceiptUrlValidator {

    private static final int MAX_URL_LENGTH = 1000;

    private ReceiptUrlValidator() {
    }

    public static String normalizeAndValidate(String receiptUrl) {
        if (receiptUrl == null) {
            return null;
        }

        String trimmedUrl = receiptUrl.trim();
        if (trimmedUrl.isEmpty()) {
            return null;
        }
        if (trimmedUrl.length() > MAX_URL_LENGTH) {
            throw new InvalidExpenseRequestException("receiptUrl must not exceed 1000 characters");
        }

        URI uri;
        try {
            uri = new URI(trimmedUrl);
        } catch (URISyntaxException exception) {
            throw new InvalidExpenseRequestException("receiptUrl must be a valid URL");
        }

        String scheme = uri.getScheme();
        if (scheme == null || !isSupportedScheme(scheme)) {
            throw new InvalidExpenseRequestException("receiptUrl must use the http or https scheme");
        }
        if (uri.getHost() == null || uri.getHost().isBlank()) {
            throw new InvalidExpenseRequestException("receiptUrl must contain a valid host");
        }
        if (uri.getRawUserInfo() != null) {
            throw new InvalidExpenseRequestException("receiptUrl must not contain user information");
        }

        int port = uri.getPort();
        if (port != -1 && !isDefaultPort(scheme, port)) {
            throw new InvalidExpenseRequestException(
                    "receiptUrl must use the default port for its scheme");
        }

        return uri.toString();
    }

    private static boolean isSupportedScheme(String scheme) {
        String normalizedScheme = scheme.toLowerCase(Locale.ROOT);
        return "http".equals(normalizedScheme) || "https".equals(normalizedScheme);
    }

    private static boolean isDefaultPort(String scheme, int port) {
        return ("http".equalsIgnoreCase(scheme) && port == 80)
                || ("https".equalsIgnoreCase(scheme) && port == 443);
    }
}
