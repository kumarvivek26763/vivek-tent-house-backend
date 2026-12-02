package com.vivektenthouse.vivektenthousebackend.gallery.service;

import com.vivektenthouse.vivektenthousebackend.gallery.exception.InvalidGalleryRequestException;

import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class GoogleDriveUrlParser {

    private static final Set<String> ALLOWED_HOSTS = Set.of("drive.google.com");
    private static final String DISPLAY_URL_PREFIX = "https://drive.google.com/uc?export=view&id=";
    private static final Pattern FILE_PATH_PATTERN =
            Pattern.compile("^/file/d/([A-Za-z0-9_-]{1,128})(?:/view)?/?$");
    private static final Pattern FILE_ID_PATTERN =
            Pattern.compile("^[A-Za-z0-9_-]{1,128}$");

    private GoogleDriveUrlParser() {
    }

    public static String extractFileId(String imageUrl) {
        if (imageUrl == null || imageUrl.isBlank()) {
            throw new InvalidGalleryRequestException("imageUrl is required");
        }

        String trimmedUrl = imageUrl.trim();
        if (trimmedUrl.length() > 1000) {
            throw new InvalidGalleryRequestException("imageUrl must not exceed 1000 characters");
        }

        URI uri;
        try {
            uri = new URI(trimmedUrl);
        } catch (URISyntaxException exception) {
            throw new InvalidGalleryRequestException("imageUrl must be a valid HTTPS Google Drive URL");
        }

        if (!"https".equalsIgnoreCase(uri.getScheme())) {
            throw new InvalidGalleryRequestException("imageUrl must use the HTTPS scheme");
        }
        if (uri.getHost() == null
                || !ALLOWED_HOSTS.contains(uri.getHost().toLowerCase(Locale.ROOT))) {
            throw new InvalidGalleryRequestException(
                    "imageUrl host is not allowed; only drive.google.com is supported");
        }
        if (uri.getRawUserInfo() != null) {
            throw new InvalidGalleryRequestException("imageUrl must not contain user information");
        }
        if (uri.getPort() != -1 && uri.getPort() != 443) {
            throw new InvalidGalleryRequestException("imageUrl must use the default HTTPS port");
        }

        String rawPath = uri.getRawPath();
        if (rawPath == null || rawPath.isEmpty()) {
            throw new InvalidGalleryRequestException("Google Drive file ID could not be extracted from imageUrl");
        }

        Matcher filePathMatcher = FILE_PATH_PATTERN.matcher(rawPath);
        if (filePathMatcher.matches()) {
            return requireValidFileId(filePathMatcher.group(1));
        }

        if ("/open".equals(rawPath) || "/uc".equals(rawPath)) {
            Map<String, List<String>> queryParameters = parseQuery(uri.getRawQuery());
            List<String> ids = queryParameters.get("id");
            if (ids == null || ids.size() != 1) {
                throw new InvalidGalleryRequestException(
                        "Google Drive file ID could not be extracted from imageUrl");
            }
            return requireValidFileId(ids.get(0));
        }

        throw new InvalidGalleryRequestException("Unsupported Google Drive URL format");
    }

    public static String buildDisplayUrl(String fileId) {
        return DISPLAY_URL_PREFIX + requireValidFileId(fileId);
    }

    private static String requireValidFileId(String fileId) {
        if (fileId == null || !FILE_ID_PATTERN.matcher(fileId).matches()) {
            throw new InvalidGalleryRequestException("imageUrl contains an invalid Google Drive file ID");
        }
        return fileId;
    }

    private static Map<String, List<String>> parseQuery(String rawQuery) {
        Map<String, List<String>> parameters = new LinkedHashMap<>();
        if (rawQuery == null || rawQuery.isEmpty()) {
            return parameters;
        }

        for (String pair : rawQuery.split("&", -1)) {
            if (pair.isEmpty()) {
                continue;
            }
            int separatorIndex = pair.indexOf('=');
            String rawKey = separatorIndex >= 0 ? pair.substring(0, separatorIndex) : pair;
            String rawValue = separatorIndex >= 0 ? pair.substring(separatorIndex + 1) : "";

            String key;
            String value;
            try {
                key = URLDecoder.decode(rawKey, StandardCharsets.UTF_8);
                value = URLDecoder.decode(rawValue, StandardCharsets.UTF_8);
            } catch (IllegalArgumentException exception) {
                throw new InvalidGalleryRequestException("imageUrl contains invalid query encoding");
            }

            parameters.computeIfAbsent(key, ignored -> new ArrayList<>()).add(value);
        }

        return parameters;
    }
}
