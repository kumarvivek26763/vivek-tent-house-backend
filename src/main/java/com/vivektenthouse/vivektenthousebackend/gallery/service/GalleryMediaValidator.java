package com.vivektenthouse.vivektenthousebackend.gallery.service;

import com.vivektenthouse.vivektenthousebackend.gallery.config.GalleryUploadProperties;
import com.vivektenthouse.vivektenthousebackend.gallery.enums.GalleryMediaType;
import com.vivektenthouse.vivektenthousebackend.gallery.exception.FileTooLargeException;
import com.vivektenthouse.vivektenthousebackend.gallery.exception.InvalidMediaFileException;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Validates gallery uploads by extension AND by sniffing the file signature, so a renamed
 * executable or an HTML page cannot be stored as an image/video.
 *
 * <p>Only a small header is read; the complete file is never loaded into memory here.</p>
 */
@Component
public class GalleryMediaValidator {

    private static final int HEADER_BYTES = 64;
    private static final int MAX_FILENAME_LENGTH = 255;

    private static final byte[] PNG_SIGNATURE = new byte[]{
            (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A
    };
    private static final byte[] EBML_SIGNATURE = new byte[]{
            0x1A, 0x45, (byte) 0xDF, (byte) 0xA3
    };

    /** ISO-BMFF brands that are actual video containers (HEIC/AVIF images are deliberately excluded). */
    private static final Set<String> MP4_BRANDS = Set.of(
            "isom", "iso2", "iso4", "avc1", "mp41", "mp42", "M4V ", "M4A ", "M4P ", "dash", "MSNV", "3gp4", "3gp5");

    private static final Map<String, DetectedFormat> ALLOWED_EXTENSIONS = buildAllowedExtensions();

    private final GalleryUploadProperties properties;

    public GalleryMediaValidator(GalleryUploadProperties properties) {
        this.properties = properties;
    }

    /** The result of validation: the trusted media type, canonical format and safe filename. */
    public record ValidatedMedia(GalleryMediaType mediaType, String format, String originalFilename) {
    }

    private record DetectedFormat(GalleryMediaType mediaType, String format) {
    }

    public ValidatedMedia validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidMediaFileException("file must not be empty");
        }

        String extension = extensionOf(safeFilename(file.getOriginalFilename()));
        DetectedFormat expected = ALLOWED_EXTENSIONS.get(extension);
        if (expected == null) {
            throw new InvalidMediaFileException(
                    "Unsupported file type. Allowed images: JPG, JPEG, PNG, WEBP. Allowed videos: MP4, MOV, WEBM.");
        }

        byte[] header = readHeader(file);
        DetectedFormat actual = detectByContent(header);
        if (actual == null) {
            throw new InvalidMediaFileException("File content is not a supported image or video.");
        }
        if (!actual.format().equals(expected.format())) {
            throw new InvalidMediaFileException("File extension does not match the uploaded content.");
        }

        long maxBytes = properties.maxBytesFor(actual.mediaType() == GalleryMediaType.VIDEO);
        if (file.getSize() > maxBytes) {
            throw new FileTooLargeException(actual.mediaType() == GalleryMediaType.VIDEO
                    ? "Video file exceeds the maximum allowed size of " + megabytes(maxBytes) + " MB."
                    : "Image file exceeds the maximum allowed size of " + megabytes(maxBytes) + " MB.");
        }

        return new ValidatedMedia(actual.mediaType(), actual.format(), safeFilename(file.getOriginalFilename()));
    }

    private byte[] readHeader(MultipartFile file) {
        try (InputStream inputStream = file.getInputStream()) {
            return inputStream.readNBytes(HEADER_BYTES);
        } catch (IOException exception) {
            throw new InvalidMediaFileException("Uploaded file could not be read.");
        }
    }

    private static DetectedFormat detectByContent(byte[] header) {
        if (isJpeg(header)) {
            return new DetectedFormat(GalleryMediaType.IMAGE, "jpg");
        }
        if (startsWith(header, PNG_SIGNATURE)) {
            return new DetectedFormat(GalleryMediaType.IMAGE, "png");
        }
        if (header.length >= 12 && ascii(header, 0, 4).equals("RIFF") && ascii(header, 8, 4).equals("WEBP")) {
            return new DetectedFormat(GalleryMediaType.IMAGE, "webp");
        }
        if (header.length >= 12 && ascii(header, 4, 4).equals("ftyp")) {
            String brand = ascii(header, 8, 4);
            if ("qt  ".equals(brand)) {
                return new DetectedFormat(GalleryMediaType.VIDEO, "mov");
            }
            if (MP4_BRANDS.contains(brand)) {
                return new DetectedFormat(GalleryMediaType.VIDEO, "mp4");
            }
            return null;
        }
        if (startsWith(header, EBML_SIGNATURE) && containsAscii(header, "webm")) {
            return new DetectedFormat(GalleryMediaType.VIDEO, "webm");
        }
        return null;
    }

    private static boolean isJpeg(byte[] header) {
        return header.length >= 3
                && (header[0] & 0xFF) == 0xFF
                && (header[1] & 0xFF) == 0xD8
                && (header[2] & 0xFF) == 0xFF;
    }

    private static boolean startsWith(byte[] header, byte[] signature) {
        if (header.length < signature.length) {
            return false;
        }
        for (int i = 0; i < signature.length; i++) {
            if (header[i] != signature[i]) {
                return false;
            }
        }
        return true;
    }

    private static String ascii(byte[] header, int offset, int length) {
        if (offset < 0 || offset + length > header.length) {
            return "";
        }
        return new String(header, offset, length, StandardCharsets.ISO_8859_1);
    }

    private static boolean containsAscii(byte[] header, String needle) {
        byte[] target = needle.getBytes(StandardCharsets.US_ASCII);
        for (int i = 0; i + target.length <= header.length; i++) {
            boolean matches = true;
            for (int j = 0; j < target.length; j++) {
                if (header[i + j] != target[j]) {
                    matches = false;
                    break;
                }
            }
            if (matches) {
                return true;
            }
        }
        return false;
    }

    private static Map<String, DetectedFormat> buildAllowedExtensions() {
        Map<String, DetectedFormat> formats = new LinkedHashMap<>();
        formats.put("jpg", new DetectedFormat(GalleryMediaType.IMAGE, "jpg"));
        formats.put("jpeg", new DetectedFormat(GalleryMediaType.IMAGE, "jpg"));
        formats.put("png", new DetectedFormat(GalleryMediaType.IMAGE, "png"));
        formats.put("webp", new DetectedFormat(GalleryMediaType.IMAGE, "webp"));
        formats.put("mp4", new DetectedFormat(GalleryMediaType.VIDEO, "mp4"));
        formats.put("mov", new DetectedFormat(GalleryMediaType.VIDEO, "mov"));
        formats.put("webm", new DetectedFormat(GalleryMediaType.VIDEO, "webm"));
        return Map.copyOf(formats);
    }

    private static String extensionOf(String filename) {
        int lastDot = filename.lastIndexOf('.');
        return lastDot < 0 || lastDot == filename.length() - 1
                ? ""
                : filename.substring(lastDot + 1).toLowerCase(Locale.ROOT);
    }

    private static String safeFilename(String filename) {
        if (filename == null || filename.isBlank()) {
            return "upload";
        }
        String cleaned = filename.replace('\\', '/');
        cleaned = cleaned.substring(cleaned.lastIndexOf('/') + 1);
        cleaned = cleaned.replaceAll("[\\p{Cntrl}]+", "").trim();
        if (cleaned.isEmpty()) {
            return "upload";
        }
        return cleaned.length() > MAX_FILENAME_LENGTH
                ? cleaned.substring(cleaned.length() - MAX_FILENAME_LENGTH)
                : cleaned;
    }

    private static long megabytes(long bytes) {
        return bytes / (1024L * 1024L);
    }
}
