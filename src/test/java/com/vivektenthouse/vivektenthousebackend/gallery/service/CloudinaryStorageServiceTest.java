package com.vivektenthouse.vivektenthousebackend.gallery.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.Uploader;
import com.vivektenthouse.vivektenthousebackend.gallery.config.GalleryUploadProperties;
import com.vivektenthouse.vivektenthousebackend.gallery.enums.GalleryMediaType;
import com.vivektenthouse.vivektenthousebackend.gallery.exception.CloudinaryAuthenticationException;
import com.vivektenthouse.vivektenthousebackend.gallery.exception.CloudinaryDeleteException;
import com.vivektenthouse.vivektenthousebackend.gallery.exception.CloudinaryUnavailableException;
import com.vivektenthouse.vivektenthousebackend.gallery.exception.CloudinaryUploadException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.File;
import java.io.IOException;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CloudinaryStorageServiceTest {

    private static final String PUBLIC_ID = "vivek-tent-house/gallery/images/abc123";
    private static final String SECURE_URL = "https://res.cloudinary.com/demo/image/upload/v1/abc123.jpg";

    @Mock
    private Cloudinary cloudinary;

    @Mock
    private Uploader uploader;

    private CloudinaryStorageService service;

    @BeforeEach
    void setUp() {
        when(cloudinary.uploader()).thenReturn(uploader);
        service = new CloudinaryStorageService(cloudinary, new GalleryUploadProperties(1024, 2048, 512));
    }

    @Test
    void uploadsImageWithImageResourceTypeAndImagesFolder() throws Exception {
        when(uploader.upload(any(File.class), anyMap())).thenReturn(Map.of(
                "public_id", PUBLIC_ID,
                "secure_url", SECURE_URL,
                "format", "jpg"));

        CloudinaryStorageService.UploadedAsset asset = service.upload(
                new File("photo.jpg"), GalleryMediaType.IMAGE, "jpg", "photo.jpg");

        assertThat(asset.publicId()).isEqualTo(PUBLIC_ID);
        assertThat(asset.secureUrl()).isEqualTo(SECURE_URL);
        assertThat(asset.format()).isEqualTo("jpg");

        @SuppressWarnings("rawtypes")
        ArgumentCaptor<Map> options = ArgumentCaptor.forClass(Map.class);
        verify(uploader).upload(any(File.class), options.capture());
        assertThat(options.getValue().get("resource_type")).isEqualTo("image");
        assertThat(((String) options.getValue().get("public_id")).startsWith("vivek-tent-house/gallery/images/")).isTrue();
        assertThat(options.getValue().get("overwrite")).isEqualTo(Boolean.FALSE);
    }

    @Test
    void uploadsVideoWithVideoResourceTypeAndChunking() throws Exception {
        when(uploader.uploadLarge(any(File.class), anyMap())).thenReturn(Map.of(
                "public_id", "vivek-tent-house/gallery/videos/def456",
                "secure_url", "https://res.cloudinary.com/demo/video/upload/v1/def456.mp4",
                "format", "mp4"));

        CloudinaryStorageService.UploadedAsset asset = service.upload(
                new File("clip.mp4"), GalleryMediaType.VIDEO, "mp4", "clip.mp4");

        assertThat(asset.format()).isEqualTo("mp4");

        @SuppressWarnings("rawtypes")
        ArgumentCaptor<Map> options = ArgumentCaptor.forClass(Map.class);
        verify(uploader).uploadLarge(any(File.class), options.capture());
        assertThat(options.getValue().get("resource_type")).isEqualTo("video");
        assertThat(((String) options.getValue().get("public_id")).startsWith("vivek-tent-house/gallery/videos/")).isTrue();
        assertThat(options.getValue().get("chunk_size")).isEqualTo(512);
    }

    @Test
    void mapsAuthenticationFailureToSafeException() throws Exception {
        when(uploader.upload(any(File.class), anyMap()))
                .thenThrow(new RuntimeException("Server returned unexpected status code - 401 - Invalid API key"));

        assertThatThrownBy(() -> service.upload(new File("photo.jpg"), GalleryMediaType.IMAGE, "jpg", "photo.jpg"))
                .isInstanceOf(CloudinaryAuthenticationException.class)
                .hasMessage("Media storage authentication failed. Check the server configuration.");
    }

    @Test
    void mapsNetworkFailureToUnavailableException() throws Exception {
        when(uploader.upload(any(File.class), anyMap())).thenThrow(new IOException("connection timed out"));

        assertThatThrownBy(() -> service.upload(new File("photo.jpg"), GalleryMediaType.IMAGE, "jpg", "photo.jpg"))
                .isInstanceOf(CloudinaryUnavailableException.class);
    }

    @Test
    void mapsOtherUploadFailuresToUploadException() throws Exception {
        when(uploader.upload(any(File.class), anyMap()))
                .thenThrow(new RuntimeException("Server returned unexpected status code - 500"));

        assertThatThrownBy(() -> service.upload(new File("photo.jpg"), GalleryMediaType.IMAGE, "jpg", "photo.jpg"))
                .isInstanceOf(CloudinaryUploadException.class)
                .hasMessage("Media upload failed. Please try again later.");
    }

    @Test
    void rejectsIncompleteResponseWithoutHttpsUrl() throws Exception {
        when(uploader.upload(any(File.class), anyMap())).thenReturn(Map.of(
                "public_id", PUBLIC_ID,
                "secure_url", "http://res.cloudinary.com/demo/image/upload/abc123.jpg"));

        assertThatThrownBy(() -> service.upload(new File("photo.jpg"), GalleryMediaType.IMAGE, "jpg", "photo.jpg"))
                .isInstanceOf(CloudinaryUploadException.class);
    }

    @Test
    void deletesImageAssetWithStoredPublicIdAndResourceType() throws Exception {
        when(uploader.destroy(anyString(), anyMap())).thenReturn(Map.of("result", "ok"));

        service.delete(PUBLIC_ID, GalleryMediaType.IMAGE);

        @SuppressWarnings("rawtypes")
        ArgumentCaptor<Map> options = ArgumentCaptor.forClass(Map.class);
        verify(uploader).destroy(org.mockito.ArgumentMatchers.eq(PUBLIC_ID), options.capture());
        assertThat(options.getValue().get("resource_type")).isEqualTo("image");
    }

    @Test
    void deletesVideoAssetWithVideoResourceType() throws Exception {
        when(uploader.destroy(anyString(), anyMap())).thenReturn(Map.of("result", "ok"));

        service.delete("vivek-tent-house/gallery/videos/xyz", GalleryMediaType.VIDEO);

        @SuppressWarnings("rawtypes")
        ArgumentCaptor<Map> options = ArgumentCaptor.forClass(Map.class);
        verify(uploader).destroy(anyString(), options.capture());
        assertThat(options.getValue().get("resource_type")).isEqualTo("video");
    }

    @Test
    void treatsNotFoundAsSuccessfulDelete() throws Exception {
        when(uploader.destroy(anyString(), anyMap())).thenReturn(Map.of("result", "not found"));

        service.delete(PUBLIC_ID, GalleryMediaType.IMAGE);
    }

    @Test
    void mapsFailedDeleteToSafeException() throws Exception {
        when(uploader.destroy(anyString(), anyMap())).thenReturn(Map.of("result", "error"));

        assertThatThrownBy(() -> service.delete(PUBLIC_ID, GalleryMediaType.IMAGE))
                .isInstanceOf(CloudinaryDeleteException.class)
                .hasMessage("Media deletion failed. Please try again later.");
    }
}
