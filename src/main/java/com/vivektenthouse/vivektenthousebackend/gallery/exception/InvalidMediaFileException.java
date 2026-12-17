package com.vivektenthouse.vivektenthousebackend.gallery.exception;

/** The uploaded bytes are not a supported image or video. */
public class InvalidMediaFileException extends InvalidGalleryRequestException {

    public InvalidMediaFileException(String message) {
        super(message);
    }
}
