package com.vivektenthouse.vivektenthousebackend.gallery.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Size limits for gallery media uploads. Defaults are deliberately conservative and can
 * be overridden with environment variables without changing code.
 */
@Component
public class GalleryUploadProperties {

    private final long maxImageBytes;
    private final long maxVideoBytes;
    private final int chunkSizeBytes;

    public GalleryUploadProperties(
            @Value("${gallery.upload.max-image-size:10485760}") long maxImageBytes,
            @Value("${gallery.upload.max-video-size:104857600}") long maxVideoBytes,
            @Value("${gallery.upload.chunk-size:10485760}") int chunkSizeBytes) {
        this.maxImageBytes = maxImageBytes;
        this.maxVideoBytes = maxVideoBytes;
        this.chunkSizeBytes = chunkSizeBytes;
    }

    public long maxImageBytes() {
        return maxImageBytes;
    }

    public long maxVideoBytes() {
        return maxVideoBytes;
    }

    public int chunkSizeBytes() {
        return chunkSizeBytes;
    }

    public long maxBytesFor(boolean video) {
        return video ? maxVideoBytes : maxImageBytes;
    }
}
