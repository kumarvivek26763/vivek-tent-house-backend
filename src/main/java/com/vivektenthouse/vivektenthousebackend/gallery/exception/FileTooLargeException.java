package com.vivektenthouse.vivektenthousebackend.gallery.exception;

/** The uploaded file exceeds the configured limit for its media type. */
public class FileTooLargeException extends InvalidGalleryRequestException {

    public FileTooLargeException(String message) {
        super(message);
    }
}
