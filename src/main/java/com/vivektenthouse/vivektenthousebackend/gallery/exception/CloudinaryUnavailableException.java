package com.vivektenthouse.vivektenthousebackend.gallery.exception;

/** The media storage service could not be reached. Message is safe for API responses. */
public class CloudinaryUnavailableException extends RuntimeException {

    public CloudinaryUnavailableException() {
        super("Media storage is temporarily unavailable. Please try again later.");
    }
}
