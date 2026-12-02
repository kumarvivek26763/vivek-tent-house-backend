package com.vivektenthouse.vivektenthousebackend.auth.security;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.jwt")
@Validated
public class JwtProperties {

    @NotBlank(message = "JWT secret is not configured. Set the JWT_SECRET environment variable "
            + "to a Base64-encoded, cryptographically secure 256-bit key")
    @Size(min = 44, max = 512, message = "JWT secret must be a Base64 value of at least 44 characters")
    private String secret;

    @Positive(message = "JWT expiration must be greater than zero")
    private long expirationMs = 3600000L;

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public long getExpirationMs() {
        return expirationMs;
    }

    public void setExpirationMs(long expirationMs) {
        this.expirationMs = expirationMs;
    }
}
