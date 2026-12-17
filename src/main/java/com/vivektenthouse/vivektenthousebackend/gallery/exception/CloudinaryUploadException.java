package com.vivektenthouse.vivektenthousebackend.gallery.exception;

/** A Cloudinary upload was rejected or otherwise failed. Message is safe for API responses. */
public class CloudinaryUploadException extends RuntimeException {

    public CloudinaryUploadException() {
        super("Media upload failed. Please try again later.");
    }
}
