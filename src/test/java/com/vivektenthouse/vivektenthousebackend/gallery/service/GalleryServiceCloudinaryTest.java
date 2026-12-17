package com.vivektenthouse.vivektenthousebackend.gallery.service;

import com.vivektenthouse.vivektenthousebackend.gallery.dto.GalleryImageRequest;
import com.vivektenthouse.vivektenthousebackend.gallery.dto.GalleryImageResponse;
import com.vivektenthouse.vivektenthousebackend.gallery.dto.GalleryImageUpdateRequest;
import com.vivektenthouse.vivektenthousebackend.gallery.dto.GalleryUploadRequest;
import com.vivektenthouse.vivektenthousebackend.gallery.entity.GalleryImage;
import com.vivektenthouse.vivektenthousebackend.gallery.enums.GalleryCategory;
import com.vivektenthouse.vivektenthousebackend.gallery.enums.GalleryMediaType;
import com.vivektenthouse.vivektenthousebackend.gallery.enums.GalleryStorageProvider;
import com.vivektenthouse.vivektenthousebackend.gallery.exception.CloudinaryDeleteException;
import com.vivektenthouse.vivektenthousebackend.gallery.exception.CloudinaryUploadException;
import com.vivektenthouse.vivektenthousebackend.gallery.exception.InvalidGalleryRequestException;
import com.vivektenthouse.vivektenthousebackend.gallery.repository.GalleryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GalleryServiceCloudinaryTest {

    @Mock
    private GalleryRepository galleryRepository;

    @Mock
    private CloudinaryStorageService cloudinaryStorageService;

    @Mock
    private GalleryMediaValidator mediaValidator;

    @InjectMocks
    private GalleryService galleryService;

    @Test
    void uploadsValidImageAndPersistsCloudinaryMetadata() {
        GalleryUploadRequest request = uploadRequest("wedding.jpg");
        when(mediaValidator.validate(any(MultipartFile.class))).thenReturn(
                new GalleryMediaValidator.ValidatedMedia(GalleryMediaType.IMAGE, "jpg", "wedding.jpg"));
        when(cloudinaryStorageService.upload(any(File.class), eq(GalleryMediaType.IMAGE), eq("jpg"), eq("wedding.jpg")))
                .thenReturn(new CloudinaryStorageService.UploadedAsset(
                        "vivek-tent-house/gallery/images/id-1",
                        "https://res.cloudinary.com/demo/image/upload/v1/id-1.jpg", "jpg"));
        when(galleryRepository.saveAndFlush(any(GalleryImage.class))).thenAnswer(invocation -> {
            GalleryImage saved = invocation.getArgument(0);
            saved.setId(42L);
            return saved;
        });

        GalleryImageResponse response = galleryService.uploadMedia(request);

        ArgumentCaptor<GalleryImage> captor = ArgumentCaptor.forClass(GalleryImage.class);
        verify(galleryRepository).saveAndFlush(captor.capture());
        GalleryImage saved = captor.getValue();
        assertThat(saved.getTitle()).isEqualTo("Wedding Decor");
        assertThat(saved.getCategory()).isEqualTo(GalleryCategory.WEDDING);
        assertThat(saved.getImageUrl()).isEqualTo("https://res.cloudinary.com/demo/image/upload/v1/id-1.jpg");
        assertThat(saved.getCloudinaryPublicId()).isEqualTo("vivek-tent-house/gallery/images/id-1");
        assertThat(saved.getMediaType()).isEqualTo(GalleryMediaType.IMAGE);
        assertThat(saved.getStorageProvider()).isEqualTo(GalleryStorageProvider.CLOUDINARY);
        assertThat(saved.getFormat()).isEqualTo("jpg");
        assertThat(saved.getOriginalFilename()).isEqualTo("wedding.jpg");
        assertThat(saved.isPublished()).isFalse();
        assertThat(saved.getDriveFileId()).isNull();

        assertThat(response.getId()).isEqualTo(42L);
        assertThat(response.getMediaType()).isEqualTo(GalleryMediaType.IMAGE);
        assertThat(response.getStorageProvider()).isEqualTo(GalleryStorageProvider.CLOUDINARY);
        assertThat(response.getCloudinaryPublicId()).isEqualTo("vivek-tent-house/gallery/images/id-1");
    }

    @Test
    void uploadsValidVideoAndPersistsVideoMetadata() {
        GalleryUploadRequest request = uploadRequest("stage.mp4");
        when(mediaValidator.validate(any(MultipartFile.class))).thenReturn(
                new GalleryMediaValidator.ValidatedMedia(GalleryMediaType.VIDEO, "mp4", "stage.mp4"));
        when(cloudinaryStorageService.upload(any(File.class), eq(GalleryMediaType.VIDEO), eq("mp4"), eq("stage.mp4")))
                .thenReturn(new CloudinaryStorageService.UploadedAsset(
                        "vivek-tent-house/gallery/videos/id-2",
                        "https://res.cloudinary.com/demo/video/upload/v1/id-2.mp4", "mp4"));
        when(galleryRepository.saveAndFlush(any(GalleryImage.class))).thenAnswer(invocation -> {
            GalleryImage saved = invocation.getArgument(0);
            saved.setId(43L);
            return saved;
        });

        GalleryImageResponse response = galleryService.uploadMedia(request);

        assertThat(response.getMediaType()).isEqualTo(GalleryMediaType.VIDEO);
        assertThat(response.getImageUrl()).isEqualTo("https://res.cloudinary.com/demo/video/upload/v1/id-2.mp4");
        assertThat(response.getFormat()).isEqualTo("mp4");
        verify(cloudinaryStorageService).upload(any(File.class), eq(GalleryMediaType.VIDEO), eq("mp4"), eq("stage.mp4"));
    }

    @Test
    void doesNotPersistAnythingWhenCloudinaryUploadFails() {
        GalleryUploadRequest request = uploadRequest("wedding.jpg");
        when(mediaValidator.validate(any(MultipartFile.class))).thenReturn(
                new GalleryMediaValidator.ValidatedMedia(GalleryMediaType.IMAGE, "jpg", "wedding.jpg"));
        when(cloudinaryStorageService.upload(any(File.class), any(), anyString(), anyString()))
                .thenThrow(new CloudinaryUploadException());

        assertThatThrownBy(() -> galleryService.uploadMedia(request))
                .isInstanceOf(CloudinaryUploadException.class);

        verify(galleryRepository, never()).saveAndFlush(any());
    }

    @Test
    void cleansUpNewAssetWhenPersistenceFails() {
        GalleryUploadRequest request = uploadRequest("wedding.jpg");
        when(mediaValidator.validate(any(MultipartFile.class))).thenReturn(
                new GalleryMediaValidator.ValidatedMedia(GalleryMediaType.IMAGE, "jpg", "wedding.jpg"));
        when(cloudinaryStorageService.upload(any(File.class), any(), anyString(), anyString()))
                .thenReturn(new CloudinaryStorageService.UploadedAsset("new-id", "https://res.cloudinary.com/x", "jpg"));
        when(galleryRepository.saveAndFlush(any(GalleryImage.class)))
                .thenThrow(new DataIntegrityViolationException("constraint"));

        assertThatThrownBy(() -> galleryService.uploadMedia(request))
                .isInstanceOf(DataIntegrityViolationException.class);

        verify(cloudinaryStorageService).delete("new-id", GalleryMediaType.IMAGE);
    }

    @Test
    void deletesCloudinaryAssetBeforeRemovingItsDatabaseRecord() {
        GalleryImage image = cloudinaryImage();

        when(galleryRepository.findById(1L)).thenReturn(Optional.of(image));

        InOrder order = inOrder(cloudinaryStorageService, galleryRepository);
        galleryService.deleteImage(1L);
        order.verify(cloudinaryStorageService).delete("vivek-tent-house/gallery/images/id-1", GalleryMediaType.IMAGE);
        order.verify(galleryRepository).delete(image);
    }

    @Test
    void deletesLegacyGoogleDriveRecordWithoutCallingCloudinary() {
        GalleryImage legacy = new GalleryImage();
        legacy.setId(2L);
        legacy.setTitle("Legacy Wedding");
        legacy.setCategory(GalleryCategory.WEDDING);
        legacy.setDriveFileId("drive-file-123");
        legacy.setImageUrl("https://drive.google.com/uc?export=view&id=drive-file-123");
        legacy.setStorageProvider(GalleryStorageProvider.GOOGLE_DRIVE);
        legacy.setMediaType(GalleryMediaType.IMAGE);

        when(galleryRepository.findById(2L)).thenReturn(Optional.of(legacy));

        galleryService.deleteImage(2L);

        verify(cloudinaryStorageService, never()).delete(anyString(), any());
        verify(galleryRepository).delete(legacy);
        assertThat(legacy.getDriveFileId()).isEqualTo("drive-file-123");
        assertThat(legacy.getImageUrl()).isEqualTo("https://drive.google.com/uc?export=view&id=drive-file-123");
    }

    @Test
    void keepsDatabaseRecordWhenCloudinaryDeleteFails() {
        GalleryImage image = cloudinaryImage();
        when(galleryRepository.findById(1L)).thenReturn(Optional.of(image));
        org.mockito.Mockito.doThrow(new CloudinaryDeleteException()).when(cloudinaryStorageService).delete(anyString(), any());

        assertThatThrownBy(() -> galleryService.deleteImage(1L))
                .isInstanceOf(CloudinaryDeleteException.class);

        verify(galleryRepository, never()).delete(any());
    }

    @Test
    void replacesMediaOnlyAfterNewUploadAndDatabaseUpdateSucceed() {
        GalleryImage image = cloudinaryImage();
        GalleryUploadRequest request = uploadRequest("stage.mp4");

        when(galleryRepository.findById(1L)).thenReturn(Optional.of(image));
        when(mediaValidator.validate(any(MultipartFile.class))).thenReturn(
                new GalleryMediaValidator.ValidatedMedia(GalleryMediaType.VIDEO, "mp4", "stage.mp4"));
        when(cloudinaryStorageService.upload(any(File.class), eq(GalleryMediaType.VIDEO), eq("mp4"), eq("stage.mp4")))
                .thenReturn(new CloudinaryStorageService.UploadedAsset(
                        "vivek-tent-house/gallery/videos/new-id", "https://res.cloudinary.com/x/new.mp4", "mp4"));
        when(galleryRepository.saveAndFlush(any(GalleryImage.class))).thenAnswer(invocation -> invocation.getArgument(0));

        GalleryImageResponse response = galleryService.replaceMedia(1L, request);

        InOrder order = inOrder(cloudinaryStorageService, galleryRepository);
        order.verify(cloudinaryStorageService).upload(any(File.class), eq(GalleryMediaType.VIDEO), eq("mp4"), eq("stage.mp4"));
        order.verify(galleryRepository).saveAndFlush(image);
        order.verify(cloudinaryStorageService).delete("vivek-tent-house/gallery/images/id-1", GalleryMediaType.IMAGE);

        assertThat(response.getMediaType()).isEqualTo(GalleryMediaType.VIDEO);
        assertThat(response.getCloudinaryPublicId()).isEqualTo("vivek-tent-house/gallery/videos/new-id");
    }

    @Test
    void refusesToReplaceLegacyGoogleDriveRecord() {
        GalleryImage legacy = new GalleryImage();
        legacy.setId(2L);
        legacy.setStorageProvider(GalleryStorageProvider.GOOGLE_DRIVE);
        when(galleryRepository.findById(2L)).thenReturn(Optional.of(legacy));

        assertThatThrownBy(() -> galleryService.replaceMedia(2L, uploadRequest("stage.mp4")))
                .isInstanceOf(InvalidGalleryRequestException.class)
                .hasMessageContaining("Legacy Google Drive records cannot be replaced");

        verify(cloudinaryStorageService, never()).upload(any(), any(), anyString(), anyString());
        verify(galleryRepository, never()).saveAndFlush(any());
    }

    @Test
    void existingCreateGalleryImageStillStoresLegacyGoogleDriveUrl() {
        GalleryImageRequest request = new GalleryImageRequest();
        request.setTitle("Existing Wedding");
        request.setCategory(GalleryCategory.WEDDING);
        request.setImageUrl("https://drive.google.com/file/d/drive-file-999/view");

        when(galleryRepository.saveAndFlush(any(GalleryImage.class))).thenAnswer(invocation -> {
            GalleryImage saved = invocation.getArgument(0);
            saved.setId(7L);
            return saved;
        });

        GalleryImageResponse response = galleryService.createGalleryImage(request);

        ArgumentCaptor<GalleryImage> captor = ArgumentCaptor.forClass(GalleryImage.class);
        verify(galleryRepository).saveAndFlush(captor.capture());
        assertThat(captor.getValue().getDriveFileId()).isEqualTo("drive-file-999");
        assertThat(captor.getValue().getImageUrl()).isEqualTo("https://drive.google.com/uc?export=view&id=drive-file-999");
        assertThat(captor.getValue().getStorageProvider()).isEqualTo(GalleryStorageProvider.GOOGLE_DRIVE);
        assertThat(captor.getValue().getMediaType()).isEqualTo(GalleryMediaType.IMAGE);
        assertThat(response.getId()).isEqualTo(7L);
        verifyNoUploadCalls();
    }

    @Test
    void existingPublishAndDisplayOrderOperationsStillWork() {
        GalleryImage image = cloudinaryImage();
        when(galleryRepository.findById(1L)).thenReturn(Optional.of(image));
        when(galleryRepository.saveAndFlush(any(GalleryImage.class))).thenAnswer(invocation -> invocation.getArgument(0));

        GalleryImageResponse published = galleryService.publishImage(1L);
        GalleryImageResponse reordered = galleryService.updateDisplayOrder(1L, 5);

        assertThat(published.isPublished()).isTrue();
        assertThat(reordered.getDisplayOrder()).isEqualTo(5);
        verifyNoUploadCalls();
    }

    @Test
    void legacyUpdateAllowsCloudinaryMetadataChangesWithoutTouchingMediaFields() {
        GalleryImage image = cloudinaryImage();
        image.setOriginalFilename("wedding.jpg");
        when(galleryRepository.findById(1L)).thenReturn(Optional.of(image));
        when(galleryRepository.saveAndFlush(any(GalleryImage.class))).thenAnswer(invocation -> invocation.getArgument(0));

        GalleryImageUpdateRequest request = legacyUpdateRequest(image.getImageUrl());
        request.setTitle("Updated Title");
        request.setCategory(GalleryCategory.BIRTHDAY);
        request.setDescription("Updated description");
        request.setFeatured(true);
        request.setDisplayOrder(3);

        GalleryImageResponse response = galleryService.updateImage(1L, request);

        ArgumentCaptor<GalleryImage> captor = ArgumentCaptor.forClass(GalleryImage.class);
        verify(galleryRepository).saveAndFlush(captor.capture());
        GalleryImage updated = captor.getValue();
        assertThat(updated.getTitle()).isEqualTo("Updated Title");
        assertThat(updated.getCategory()).isEqualTo(GalleryCategory.BIRTHDAY);
        assertThat(updated.getDescription()).isEqualTo("Updated description");
        assertThat(updated.isFeatured()).isTrue();
        assertThat(updated.getDisplayOrder()).isEqualTo(3);
        assertThat(updated.getImageUrl()).isEqualTo("https://res.cloudinary.com/demo/image/upload/v1/id-1.jpg");
        assertThat(updated.getCloudinaryPublicId()).isEqualTo("vivek-tent-house/gallery/images/id-1");
        assertThat(updated.getFormat()).isEqualTo("jpg");
        assertThat(updated.getOriginalFilename()).isEqualTo("wedding.jpg");
        assertThat(updated.getDriveFileId()).isNull();
        assertThat(updated.getStorageProvider()).isEqualTo(GalleryStorageProvider.CLOUDINARY);
        assertThat(response.getCloudinaryPublicId()).isEqualTo("vivek-tent-house/gallery/images/id-1");
        verifyNoUploadCalls();
    }

    @Test
    void legacyUpdateRejectsAttemptToReplaceCloudinaryUrl() {
        GalleryImage image = cloudinaryImage();
        when(galleryRepository.findById(1L)).thenReturn(Optional.of(image));

        assertThatThrownBy(() -> galleryService.updateImage(
                1L, legacyUpdateRequest("https://drive.google.com/file/d/drive-file-999/view")))
                .isInstanceOf(InvalidGalleryRequestException.class)
                .hasMessageContaining("Cannot change imageUrl of a Cloudinary record")
                .hasMessageContaining("/api/v1/gallery/admin/1/media");

        assertThatThrownBy(() -> galleryService.updateImage(
                1L, legacyUpdateRequest("https://res.cloudinary.com/demo/image/upload/v1/another-id.jpg")))
                .isInstanceOf(InvalidGalleryRequestException.class)
                .hasMessageContaining("Cannot change imageUrl of a Cloudinary record");

        verify(galleryRepository, never()).saveAndFlush(any());
        verifyNoUploadCalls();
        assertThat(image.getImageUrl()).isEqualTo("https://res.cloudinary.com/demo/image/upload/v1/id-1.jpg");
        assertThat(image.getCloudinaryPublicId()).isEqualTo("vivek-tent-house/gallery/images/id-1");
    }

    @Test
    void legacyUpdateStillUpdatesExistingGoogleDriveRecord() {
        GalleryImage legacy = new GalleryImage();
        legacy.setId(2L);
        legacy.setTitle("Old Wedding");
        legacy.setCategory(GalleryCategory.WEDDING);
        legacy.setDriveFileId("old-file");
        legacy.setImageUrl("https://drive.google.com/uc?export=view&id=old-file");
        legacy.setStorageProvider(GalleryStorageProvider.GOOGLE_DRIVE);

        when(galleryRepository.findById(2L)).thenReturn(Optional.of(legacy));
        when(galleryRepository.saveAndFlush(any(GalleryImage.class))).thenAnswer(invocation -> invocation.getArgument(0));

        GalleryImageUpdateRequest request = legacyUpdateRequest("https://drive.google.com/file/d/new-file/view");
        request.setTitle("New Wedding");
        request.setCategory(GalleryCategory.RECEPTION);

        GalleryImageResponse response = galleryService.updateImage(2L, request);

        assertThat(legacy.getTitle()).isEqualTo("New Wedding");
        assertThat(legacy.getCategory()).isEqualTo(GalleryCategory.RECEPTION);
        assertThat(legacy.getDriveFileId()).isEqualTo("new-file");
        assertThat(legacy.getImageUrl()).isEqualTo("https://drive.google.com/uc?export=view&id=new-file");
        assertThat(legacy.getStorageProvider()).isEqualTo(GalleryStorageProvider.GOOGLE_DRIVE);
        assertThat(response.getDriveFileId()).isEqualTo("new-file");
        verifyNoUploadCalls();
    }

    private void verifyNoUploadCalls() {
        verify(cloudinaryStorageService, never()).upload(any(), any(), anyString(), anyString());
        verify(cloudinaryStorageService, never()).delete(anyString(), any());
    }

    private static GalleryImageUpdateRequest legacyUpdateRequest(String imageUrl) {
        GalleryImageUpdateRequest request = new GalleryImageUpdateRequest();
        request.setTitle("Wedding Decor");
        request.setCategory(GalleryCategory.WEDDING);
        request.setImageUrl(imageUrl);
        return request;
    }

    private static GalleryUploadRequest uploadRequest(String filename) {
        GalleryUploadRequest request = new GalleryUploadRequest();
        request.setFile(new MockMultipartFile("file", filename, "application/octet-stream", new byte[]{1, 2, 3}));
        request.setTitle("Wedding Decor");
        request.setCategory(GalleryCategory.WEDDING);
        return request;
    }

    private static GalleryImage cloudinaryImage() {
        GalleryImage image = new GalleryImage();
        image.setId(1L);
        image.setTitle("Cloudinary Wedding");
        image.setCategory(GalleryCategory.WEDDING);
        image.setImageUrl("https://res.cloudinary.com/demo/image/upload/v1/id-1.jpg");
        image.setStorageProvider(GalleryStorageProvider.CLOUDINARY);
        image.setMediaType(GalleryMediaType.IMAGE);
        image.setCloudinaryPublicId("vivek-tent-house/gallery/images/id-1");
        image.setFormat("jpg");
        return image;
    }
}
