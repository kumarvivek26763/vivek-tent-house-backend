package com.vivektenthouse.vivektenthousebackend.gallery.exception;

/** A Cloudinary asset deletion failed. Message is safe for API responses. */
public class CloudinaryDeleteException extends RuntimeException {

    public CloudinaryDeleteException() {
        super("Media deletion failed. Please try again later.");
    }
}
