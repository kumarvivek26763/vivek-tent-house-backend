package com.vivektenthouse.vivektenthousebackend.gallery.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.vivektenthouse.vivektenthousebackend.gallery.config.GalleryUploadProperties;
import com.vivektenthouse.vivektenthousebackend.gallery.enums.GalleryMediaType;
import com.vivektenthouse.vivektenthousebackend.gallery.exception.CloudinaryAuthenticationException;
import com.vivektenthouse.vivektenthousebackend.gallery.exception.CloudinaryDeleteException;
import com.vivektenthouse.vivektenthousebackend.gallery.exception.CloudinaryUnavailableException;
import com.vivektenthouse.vivektenthousebackend.gallery.exception.CloudinaryUploadException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * The only component allowed to talk to Cloudinary. All calls are signed, server-side
 * calls made with the application's credentials; no credential or upload signature is
 * ever returned to a client.
 */
@Service
public class CloudinaryStorageService {

    private static final Logger log = LoggerFactory.getLogger(CloudinaryStorageService.class);

    private static final String IMAGE_FOLDER = "vivek-tent-house/gallery/images";
    private static final String VIDEO_FOLDER = "vivek-tent-house/gallery/videos";

    private final Cloudinary cloudinary;
    private final GalleryUploadProperties properties;

    public CloudinaryStorageService(Cloudinary cloudinary, GalleryUploadProperties properties) {
        this.cloudinary = cloudinary;
        this.properties = properties;
    }

    /** Metadata returned by a successful Cloudinary upload. */
    public record UploadedAsset(String publicId, String secureUrl, String format) {
    }

    public UploadedAsset upload(File file, GalleryMediaType mediaType, String format, String originalFilename) {
        boolean video = mediaType == GalleryMediaType.VIDEO;
        String folder = video ? VIDEO_FOLDER : IMAGE_FOLDER;
        String publicId = folder + "/" + UUID.randomUUID().toString().replace("-", "");
        String resourceType = resourceType(mediaType);

        Map<String, Object> options = ObjectUtils.asMap(
                "public_id", publicId,
                "resource_type", resourceType,
                "overwrite", Boolean.FALSE,
                "unique_filename", Boolean.FALSE,
                "filename", originalFilename);
        if (video) {
            // Chunked upload keeps peak memory bounded for large videos.
            options.put("chunk_size", properties.chunkSizeBytes());
        }

        final Map<String, Object> result;
        try {
            result = video
                    ? cloudinary.uploader().uploadLarge(file, options)
                    : cloudinary.uploader().upload(file, options);
        } catch (IOException exception) {
            log.warn("Cloudinary upload could not reach the media service ({})", exception.getClass().getSimpleName());
            throw new CloudinaryUnavailableException();
        } catch (RuntimeException exception) {
            throw classify(exception, new CloudinaryUploadException(), "upload");
        }

        String returnedPublicId = stringValue(result, "public_id");
        String secureUrl = stringValue(result, "secure_url");
        if (returnedPublicId == null || secureUrl == null || !secureUrl.startsWith("https://")) {
            log.warn("Cloudinary upload returned an incomplete response");
            throw new CloudinaryUploadException();
        }
        String returnedFormat = stringValue(result, "format");
        return new UploadedAsset(returnedPublicId, secureUrl,
                returnedFormat == null ? format : returnedFormat);
    }

    /**
     * Deletes exactly the stored public ID with its stored resource type.
     * A "not found" response is treated as success (idempotent delete).
     */
    public void delete(String publicId, GalleryMediaType mediaType) {
        if (publicId == null || publicId.isBlank()) {
            return;
        }

        Map<String, Object> options = ObjectUtils.asMap(
                "resource_type", resourceType(mediaType),
                "invalidate", Boolean.TRUE);

        final Map<String, Object> result;
        try {
            result = cloudinary.uploader().destroy(publicId, options);
        } catch (IOException exception) {
            log.warn("Cloudinary delete could not reach the media service ({})", exception.getClass().getSimpleName());
            throw new CloudinaryUnavailableException();
        } catch (RuntimeException exception) {
            throw classify(exception, new CloudinaryDeleteException(), "delete");
        }

        String outcome = stringValue(result, "result");
        if (outcome != null && "error".equalsIgnoreCase(outcome)) {
            log.warn("Cloudinary delete was rejected by the media service");
            throw new CloudinaryDeleteException();
        }
    }

    private static String resourceType(GalleryMediaType mediaType) {
        return mediaType == GalleryMediaType.VIDEO ? "video" : "image";
    }

    private static String stringValue(Map<String, Object> result, String key) {
        if (result == null) {
            return null;
        }
        Object value = result.get(key);
        return value == null ? null : value.toString();
    }

    /**
     * Maps SDK failures to safe API errors. Only exception class names are logged;
     * raw SDK messages may contain server response details and are never exposed.
     */
    private static RuntimeException classify(RuntimeException exception, RuntimeException fallback, String operation) {
        String message = exception.getMessage() == null ? "" : exception.getMessage().toLowerCase(Locale.ROOT);
        if (message.contains("401") || message.contains("403")
                || message.contains("invalid api key") || message.contains("invalid api secret")
                || message.contains("signature") || message.contains("authentication")
                || message.contains("api_key") || message.contains("api_secret")) {
            log.warn("Cloudinary {} rejected the server credentials ({})", operation, exception.getClass().getSimpleName());
            return new CloudinaryAuthenticationException();
        }
        log.warn("Cloudinary {} failed ({})", operation, exception.getClass().getSimpleName());
        return fallback;
    }
}
