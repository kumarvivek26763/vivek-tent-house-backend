package com.vivektenthouse.vivektenthousebackend.config;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Creates the single, reusable, server-side Cloudinary client used by the gallery module.
 *
 * <p>Credentials are read only from the environment-backed properties declared in
 * {@code application.properties}. No credential value is logged or returned by any API.
 * The application fails fast, with a message that names the missing variables but never
 * prints their values, when a production deployment is missing configuration.</p>
 */
@Configuration
public class CloudinaryConfig {

    @Bean
    public Cloudinary cloudinary(
            @Value("${cloudinary.cloud-name:}") String cloudName,
            @Value("${cloudinary.api-key:}") String apiKey,
            @Value("${cloudinary.api-secret:}") String apiSecret,
            @Value("${cloudinary.secure:true}") boolean secure) {

        if (isMissing(cloudName) || isMissing(apiKey) || isMissing(apiSecret)) {
            throw new IllegalStateException(
                    "Cloudinary is not configured. Set CLOUDINARY_CLOUD_NAME, "
                            + "CLOUDINARY_API_KEY and CLOUDINARY_API_SECRET before starting the application.");
        }

        return new Cloudinary(ObjectUtils.asMap(
                "cloud_name", cloudName.trim(),
                "api_key", apiKey.trim(),
                "api_secret", apiSecret.trim(),
                "secure", secure));
    }

    private static boolean isMissing(String value) {
        return value == null || value.isBlank();
    }
}
