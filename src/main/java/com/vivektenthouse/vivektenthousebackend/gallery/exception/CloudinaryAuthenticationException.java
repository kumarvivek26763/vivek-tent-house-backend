package com.vivektenthouse.vivektenthousebackend.gallery.exception;

/**
 * Cloudinary rejected the server-side credentials/signature. This indicates a deployment
 * configuration problem, never a client error. No credential value is included in the message.
 */
public class CloudinaryAuthenticationException extends RuntimeException {

    public CloudinaryAuthenticationException() {
        super("Media storage authentication failed. Check the server configuration.");
    }
}
