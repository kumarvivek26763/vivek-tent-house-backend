package com.vivektenthouse.vivektenthousebackend.gallery.service;

import com.vivektenthouse.vivektenthousebackend.gallery.config.GalleryUploadProperties;
import com.vivektenthouse.vivektenthousebackend.gallery.enums.GalleryMediaType;
import com.vivektenthouse.vivektenthousebackend.gallery.exception.FileTooLargeException;
import com.vivektenthouse.vivektenthousebackend.gallery.exception.InvalidMediaFileException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GalleryMediaValidatorTest {

    private static final GalleryUploadProperties DEFAULT_PROPERTIES =
            new GalleryUploadProperties(10 * 1024 * 1024L, 100 * 1024 * 1024L, 10 * 1024 * 1024);

    private final GalleryMediaValidator validator = new GalleryMediaValidator(DEFAULT_PROPERTIES);

    @Test
    void acceptsValidJpegImage() {
        byte[] jpeg = concat(new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0}, new byte[64]);

        GalleryMediaValidator.ValidatedMedia result = validator.validate(
                new MockMultipartFile("file", "wedding.jpg", "image/jpeg", jpeg));

        assertThat(result.mediaType()).isEqualTo(GalleryMediaType.IMAGE);
        assertThat(result.format()).isEqualTo("jpg");
        assertThat(result.originalFilename()).isEqualTo("wedding.jpg");
    }

    @Test
    void acceptsValidPngAndWebpImages() {
        GalleryMediaValidator.ValidatedMedia png = validator.validate(new MockMultipartFile("file", "decor.png",
                "image/png", new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A}));
        assertThat(png.mediaType()).isEqualTo(GalleryMediaType.IMAGE);
        assertThat(png.format()).isEqualTo("png");

        byte[] webp = "RIFF----WEBPVP8 ".getBytes(StandardCharsets.US_ASCII);
        GalleryMediaValidator.ValidatedMedia result = validator.validate(
                new MockMultipartFile("file", "stage.webp", "image/webp", webp));
        assertThat(result.mediaType()).isEqualTo(GalleryMediaType.IMAGE);
        assertThat(result.format()).isEqualTo("webp");
    }

    @Test
    void acceptsValidMp4MovAndWebmVideos() {
        byte[] mp4 = isoBmff("isom");
        GalleryMediaValidator.ValidatedMedia mp4Result = validator.validate(
                new MockMultipartFile("file", "highlight.mp4", "video/mp4", mp4));
        assertThat(mp4Result.mediaType()).isEqualTo(GalleryMediaType.VIDEO);
        assertThat(mp4Result.format()).isEqualTo("mp4");

        GalleryMediaValidator.ValidatedMedia movResult = validator.validate(
                new MockMultipartFile("file", "highlight.mov", "video/quicktime", isoBmff("qt  ")));
        assertThat(movResult.mediaType()).isEqualTo(GalleryMediaType.VIDEO);
        assertThat(movResult.format()).isEqualTo("mov");

        GalleryMediaValidator.ValidatedMedia webmResult = validator.validate(
                new MockMultipartFile("file", "highlight.webm", "video/webm", webm()));
        assertThat(webmResult.mediaType()).isEqualTo(GalleryMediaType.VIDEO);
        assertThat(webmResult.format()).isEqualTo("webm");
    }

    @Test
    void rejectsUnsupportedFileType() {
        MockMultipartFile file = new MockMultipartFile("file", "malware.exe", "application/octet-stream",
                isoBmff("isom"));

        assertThatThrownBy(() -> validator.validate(file))
                .isInstanceOf(InvalidMediaFileException.class)
                .hasMessageContaining("Unsupported file type");
    }

    @Test
    void rejectsContentThatDoesNotMatchExtension() {
        MockMultipartFile file = new MockMultipartFile("file", "fake.jpg", "image/jpeg",
                new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A});

        assertThatThrownBy(() -> validator.validate(file))
                .isInstanceOf(InvalidMediaFileException.class)
                .hasMessageContaining("does not match");
    }

    @Test
    void rejectsEmptyFile() {
        MockMultipartFile file = new MockMultipartFile("file", "empty.jpg", "image/jpeg", new byte[0]);

        assertThatThrownBy(() -> validator.validate(file))
                .isInstanceOf(InvalidMediaFileException.class)
                .hasMessageContaining("must not be empty");
    }

    @Test
    void rejectsOversizedFile() {
        GalleryMediaValidator smallLimits = new GalleryMediaValidator(
                new GalleryUploadProperties(8L, 16L, 4));
        MockMultipartFile file = new MockMultipartFile("file", "large.jpg", "image/jpeg",
                concat(new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF}, new byte[10]));

        assertThatThrownBy(() -> smallLimits.validate(file))
                .isInstanceOf(FileTooLargeException.class)
                .hasMessageContaining("maximum allowed size");
    }

    @Test
    void rejectsHeicImageDisguisedAsMp4() {
        MockMultipartFile file = new MockMultipartFile("file", "photo.mp4", "video/mp4", isoBmff("heic"));

        assertThatThrownBy(() -> validator.validate(file))
                .isInstanceOf(InvalidMediaFileException.class)
                .hasMessageContaining("not a supported image or video");
    }

    @Test
    void rejectsNonMediaContentEvenWithAllowedExtension() {
        MockMultipartFile file = new MockMultipartFile("file", "payload.jpg", "image/jpeg",
                "<script>alert(1)</script>".getBytes(StandardCharsets.UTF_8));

        assertThatThrownBy(() -> validator.validate(file))
                .isInstanceOf(InvalidMediaFileException.class)
                .hasMessageContaining("not a supported image or video");
    }

    private static byte[] isoBmff(String brand) {
        byte[] result = new byte[24];
        byte[] marker = "ftyp".getBytes(StandardCharsets.US_ASCII);
        byte[] majorBrand = brand.getBytes(StandardCharsets.US_ASCII);
        System.arraycopy(marker, 0, result, 4, marker.length);
        System.arraycopy(majorBrand, 0, result, 8, majorBrand.length);
        return result;
    }

    private static byte[] webm() {
        byte[] result = new byte[40];
        result[0] = 0x1A;
        result[1] = 0x45;
        result[2] = (byte) 0xDF;
        result[3] = (byte) 0xA3;
        byte[] docType = "webm".getBytes(StandardCharsets.US_ASCII);
        System.arraycopy(docType, 0, result, 28, docType.length);
        return result;
    }

    private static byte[] concat(byte[] first, byte[] second) {
        byte[] result = new byte[first.length + second.length];
        System.arraycopy(first, 0, result, 0, first.length);
        System.arraycopy(second, 0, result, first.length, second.length);
        return result;
    }
}
