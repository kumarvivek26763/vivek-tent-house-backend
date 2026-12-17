package com.vivektenthouse.vivektenthousebackend.gallery.service;

import com.vivektenthouse.vivektenthousebackend.gallery.dto.GalleryImageOrderRequest;
import com.vivektenthouse.vivektenthousebackend.gallery.dto.GalleryImageRequest;
import com.vivektenthouse.vivektenthousebackend.gallery.dto.GalleryImageResponse;
import com.vivektenthouse.vivektenthousebackend.gallery.dto.GalleryImageStatusRequest;
import com.vivektenthouse.vivektenthousebackend.gallery.dto.GalleryImageUpdateRequest;
import com.vivektenthouse.vivektenthousebackend.gallery.dto.GalleryUploadRequest;
import com.vivektenthouse.vivektenthousebackend.gallery.entity.GalleryImage;
import com.vivektenthouse.vivektenthousebackend.gallery.enums.GalleryCategory;
import com.vivektenthouse.vivektenthousebackend.gallery.enums.GalleryMediaType;
import com.vivektenthouse.vivektenthousebackend.gallery.enums.GalleryStorageProvider;
import com.vivektenthouse.vivektenthousebackend.gallery.exception.InvalidGalleryRequestException;
import com.vivektenthouse.vivektenthousebackend.gallery.exception.InvalidMediaFileException;
import com.vivektenthouse.vivektenthousebackend.gallery.repository.GalleryRepository;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class GalleryService {

    private static final Logger log = LoggerFactory.getLogger(GalleryService.class);
    private static final int MAX_PAGE_SIZE = 100;

    private final GalleryRepository galleryRepository;
    private final CloudinaryStorageService cloudinaryStorageService;
    private final GalleryMediaValidator mediaValidator;

    public GalleryService(GalleryRepository galleryRepository,
                          CloudinaryStorageService cloudinaryStorageService,
                          GalleryMediaValidator mediaValidator) {
        this.galleryRepository = galleryRepository;
        this.cloudinaryStorageService = cloudinaryStorageService;
        this.mediaValidator = mediaValidator;
    }

    // ------------------------------------------------------------------
    // Existing JSON / Google Drive operations (unchanged behaviour)
    // ------------------------------------------------------------------

    @Transactional
    public GalleryImageResponse createGalleryImage(GalleryImageRequest request) {
        String title = requireTitle(request.getTitle());
        GalleryCategory category = requireCategory(request.getCategory());
        String fileId = GoogleDriveUrlParser.extractFileId(request.getImageUrl());

        GalleryImage image = new GalleryImage();
        image.setTitle(title);
        image.setDescription(trimToNull(request.getDescription()));
        image.setCategory(category);
        image.setDriveFileId(fileId);
        image.setImageUrl(GoogleDriveUrlParser.buildDisplayUrl(fileId));
        image.setFeatured(Boolean.TRUE.equals(request.getFeatured()));
        image.setPublished(false);
        image.setDisplayOrder(requireDisplayOrder(request.getDisplayOrder(), 0));

        GalleryImage savedImage = galleryRepository.saveAndFlush(image);
        return toResponse(savedImage);
    }

    public List<GalleryImageResponse> getAllImages(int page, int size) {
        Page<GalleryImage> images = galleryRepository.findAll(buildPageable(page, size));
        return toResponseList(images);
    }

    public GalleryImageResponse getImageById(Long id) {
        return toResponse(findImage(id));
    }

    public GalleryImageResponse getPublicImageById(Long id) {
        GalleryImage image = galleryRepository.findByIdAndPublishedTrue(id)
                .orElseThrow(() -> new EntityNotFoundException("Published gallery image not found with id: " + id));
        return toResponse(image);
    }

    @Transactional
    public GalleryImageResponse updateImage(Long id, GalleryImageUpdateRequest request) {
        GalleryImage image = findImage(id);
        String title = requireTitle(request.getTitle());
        GalleryCategory category = requireCategory(request.getCategory());

        if (image.getStorageProvider() == GalleryStorageProvider.CLOUDINARY) {
            // The legacy JSON endpoint must never mutate the media pointer of a Cloudinary
            // asset. Metadata-only updates are allowed when the caller echoes the stored URL;
            // any attempt to change it is rejected before anything is persisted.
            String requestedUrl = request.getImageUrl();
            if (requestedUrl == null || !requestedUrl.trim().equals(image.getImageUrl())) {
                throw new InvalidGalleryRequestException(
                        "Cannot change imageUrl of a Cloudinary record through this endpoint. "
                                + "Use PUT /api/v1/gallery/admin/" + id + "/media to replace the media.");
            }
            // driveFileId, imageUrl, cloudinaryPublicId, format and originalFilename stay untouched.
        } else {
            String fileId = GoogleDriveUrlParser.extractFileId(request.getImageUrl());
            image.setDriveFileId(fileId);
            image.setImageUrl(GoogleDriveUrlParser.buildDisplayUrl(fileId));
        }

        image.setTitle(title);
        image.setDescription(trimToNull(request.getDescription()));
        image.setCategory(category);
        if (request.getFeatured() != null) {
            image.setFeatured(request.getFeatured());
        }
        if (request.getDisplayOrder() != null) {
            image.setDisplayOrder(requireDisplayOrder(request.getDisplayOrder(), image.getDisplayOrder()));
        }

        GalleryImage savedImage = galleryRepository.saveAndFlush(image);
        return toResponse(savedImage);
    }

    @Transactional
    public void deleteImage(Long id) {
        GalleryImage image = findImage(id);

        // The stored provider, not a URL guess, decides whether Cloudinary is called.
        // Legacy Google Drive records never reach the Cloudinary SDK.
        if (image.getStorageProvider() == GalleryStorageProvider.CLOUDINARY
                && image.getCloudinaryPublicId() != null
                && !image.getCloudinaryPublicId().isBlank()) {
            cloudinaryStorageService.delete(image.getCloudinaryPublicId(), image.getMediaType());
        }

        // The DB row is removed only after the Cloudinary deletion succeeded.
        galleryRepository.delete(image);
        galleryRepository.flush();
    }

    public List<GalleryImageResponse> searchImages(String title, int page, int size) {
        String searchTerm = requireSearchTerm(title, "title");
        Page<GalleryImage> images = galleryRepository.findByPublishedTrueAndTitleContainingIgnoreCase(
                searchTerm, buildPageable(page, size));
        return toResponseList(images);
    }

    public List<GalleryImageResponse> getImagesByCategory(GalleryCategory category, int page, int size) {
        GalleryCategory requiredCategory = requireCategory(category);
        Page<GalleryImage> images = galleryRepository.findByPublishedTrueAndCategory(
                requiredCategory, buildPageable(page, size));
        return toResponseList(images);
    }

    public List<GalleryImageResponse> getPublishedImages(int page, int size) {
        Page<GalleryImage> images = galleryRepository.findByPublishedTrue(buildPageable(page, size));
        return toResponseList(images);
    }

    public List<GalleryImageResponse> getFeaturedImages(int page, int size) {
        Page<GalleryImage> images = galleryRepository.findByPublishedTrueAndFeaturedTrue(
                buildPageable(page, size));
        return toResponseList(images);
    }

    @Transactional
    public GalleryImageResponse publishImage(Long id) {
        GalleryImage image = findImage(id);
        image.setPublished(true);
        GalleryImage savedImage = galleryRepository.saveAndFlush(image);
        return toResponse(savedImage);
    }

    @Transactional
    public GalleryImageResponse unpublishImage(Long id) {
        GalleryImage image = findImage(id);
        image.setPublished(false);
        GalleryImage savedImage = galleryRepository.saveAndFlush(image);
        return toResponse(savedImage);
    }

    @Transactional
    public GalleryImageResponse updateDisplayOrder(Long id, int displayOrder) {
        GalleryImage image = findImage(id);
        image.setDisplayOrder(requireDisplayOrder(displayOrder, image.getDisplayOrder()));
        GalleryImage savedImage = galleryRepository.saveAndFlush(image);
        return toResponse(savedImage);
    }

    @Transactional
    public GalleryImageResponse markAsFeatured(Long id, boolean featured) {
        GalleryImage image = findImage(id);
        image.setFeatured(featured);
        GalleryImage savedImage = galleryRepository.saveAndFlush(image);
        return toResponse(savedImage);
    }

    // ------------------------------------------------------------------
    // Cloudinary upload / replacement
    // ------------------------------------------------------------------

    @Transactional
    public GalleryImageResponse uploadMedia(GalleryUploadRequest request) {
        String title = requireTitle(request.getTitle());
        GalleryCategory category = requireCategory(request.getCategory());
        int displayOrder = requireDisplayOrder(request.getDisplayOrder(), 0);
        GalleryMediaValidator.ValidatedMedia validated = mediaValidator.validate(request.getFile());

        CloudinaryStorageService.UploadedAsset asset = uploadToStorage(request.getFile(), validated);

        GalleryImage image = new GalleryImage();
        image.setTitle(title);
        image.setDescription(trimToNull(request.getDescription()));
        image.setCategory(category);
        image.setFeatured(Boolean.TRUE.equals(request.getFeatured()));
        image.setPublished(false);
        image.setDisplayOrder(displayOrder);
        applyAsset(image, asset, validated);

        GalleryImage savedImage;
        try {
            savedImage = galleryRepository.saveAndFlush(image);
        } catch (RuntimeException exception) {
            cleanupNewAsset(asset, validated.mediaType());
            throw exception;
        }
        return toResponse(savedImage);
    }

    /**
     * Replaces the media of an existing CLOUDINARY record. Legacy Google Drive records are
     * deliberately not modified in place: their original URLs are never overwritten.
     */
    @Transactional
    public GalleryImageResponse replaceMedia(Long id, GalleryUploadRequest request) {
        GalleryImage image = findImage(id);
        if (image.getStorageProvider() != GalleryStorageProvider.CLOUDINARY) {
            throw new InvalidGalleryRequestException(
                    "Legacy Google Drive records cannot be replaced in place; create a new Cloudinary upload instead.");
        }

        GalleryMediaValidator.ValidatedMedia validated = mediaValidator.validate(request.getFile());
        String title = request.getTitle() == null || request.getTitle().isBlank()
                ? image.getTitle()
                : requireTitle(request.getTitle());
        GalleryCategory category = request.getCategory() == null ? image.getCategory() : request.getCategory();

        String previousPublicId = image.getCloudinaryPublicId();
        GalleryMediaType previousMediaType = image.getMediaType();

        CloudinaryStorageService.UploadedAsset asset = uploadToStorage(request.getFile(), validated);

        image.setTitle(title);
        image.setCategory(category);
        if (request.getDescription() != null) {
            image.setDescription(trimToNull(request.getDescription()));
        }
        if (request.getFeatured() != null) {
            image.setFeatured(request.getFeatured());
        }
        if (request.getDisplayOrder() != null) {
            image.setDisplayOrder(requireDisplayOrder(request.getDisplayOrder(), image.getDisplayOrder()));
        }
        applyAsset(image, asset, validated);

        GalleryImage savedImage;
        try {
            savedImage = galleryRepository.saveAndFlush(image);
        } catch (RuntimeException exception) {
            cleanupNewAsset(asset, validated.mediaType());
            throw exception;
        }

        // Old asset is removed only after the replacement upload and DB update succeeded.
        deletePreviousAssetAfterCommit(previousPublicId, previousMediaType);
        return toResponse(savedImage);
    }

    private CloudinaryStorageService.UploadedAsset uploadToStorage(
            MultipartFile file, GalleryMediaValidator.ValidatedMedia validated) {
        Path temporaryFile = null;
        try {
            temporaryFile = Files.createTempFile("vth-gallery-", "." + validated.format());
            file.transferTo(temporaryFile.toFile());
            return cloudinaryStorageService.upload(
                    temporaryFile.toFile(), validated.mediaType(), validated.format(), validated.originalFilename());
        } catch (IOException exception) {
            throw new InvalidMediaFileException("Uploaded file could not be processed.");
        } finally {
            deleteTemporaryFile(temporaryFile);
        }
    }

    private static void applyAsset(GalleryImage image,
                                   CloudinaryStorageService.UploadedAsset asset,
                                   GalleryMediaValidator.ValidatedMedia validated) {
        // image_url is reused as the single URL field in the API contract; for Cloudinary
        // records it holds the HTTPS secure_url returned by the SDK.
        image.setImageUrl(asset.secureUrl());
        image.setCloudinaryPublicId(asset.publicId());
        image.setFormat(asset.format());
        image.setOriginalFilename(validated.originalFilename());
        image.setMediaType(validated.mediaType());
        image.setStorageProvider(GalleryStorageProvider.CLOUDINARY);
        image.setDriveFileId(null);
    }

    private void cleanupNewAsset(CloudinaryStorageService.UploadedAsset asset, GalleryMediaType mediaType) {
        try {
            cloudinaryStorageService.delete(asset.publicId(), mediaType);
        } catch (RuntimeException cleanupFailure) {
            log.warn("Could not clean up a newly uploaded asset after a persistence failure");
        }
    }

    private void deletePreviousAssetAfterCommit(String publicId, GalleryMediaType mediaType) {
        if (publicId == null || publicId.isBlank()) {
            return;
        }
        Runnable cleanup = () -> {
            try {
                cloudinaryStorageService.delete(publicId, mediaType);
            } catch (RuntimeException cleanupFailure) {
                log.warn("Replacement succeeded but cleanup of the previous Cloudinary asset failed");
            }
        };
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    cleanup.run();
                }
            });
        } else {
            // No transaction (e.g. a plain unit test): cleanup immediately.
            cleanup.run();
        }
    }

    private static void deleteTemporaryFile(Path temporaryFile) {
        if (temporaryFile == null) {
            return;
        }
        try {
            Files.deleteIfExists(temporaryFile);
        } catch (IOException ignored) {
            log.warn("Could not remove a temporary upload file");
        }
    }

    // ------------------------------------------------------------------
    // Shared helpers
    // ------------------------------------------------------------------

    private GalleryImage findImage(Long id) {
        return galleryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Gallery image not found with id: " + id));
    }

    private PageRequest buildPageable(int page, int size) {
        if (page < 0) {
            throw new InvalidGalleryRequestException("page must be greater than or equal to 0");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new InvalidGalleryRequestException("size must be between 1 and " + MAX_PAGE_SIZE);
        }

        return PageRequest.of(page, size, Sort.by(
                Sort.Order.asc("displayOrder"),
                Sort.Order.desc("createdAt"),
                Sort.Order.asc("id")
        ));
    }

    private String requireTitle(String title) {
        String normalizedTitle = trimToNull(title);
        if (normalizedTitle == null) {
            throw new InvalidGalleryRequestException("title is required");
        }
        return normalizedTitle;
    }

    private GalleryCategory requireCategory(GalleryCategory category) {
        if (category == null) {
            throw new InvalidGalleryRequestException("category is required");
        }
        return category;
    }

    private String requireSearchTerm(String value, String fieldName) {
        String normalizedValue = trimToNull(value);
        if (normalizedValue == null) {
            throw new InvalidGalleryRequestException(fieldName + " must not be blank");
        }
        return normalizedValue;
    }

    private int requireDisplayOrder(Integer displayOrder, int fallback) {
        if (displayOrder == null) {
            return fallback;
        }
        if (displayOrder < 0) {
            throw new InvalidGalleryRequestException("displayOrder must be greater than or equal to 0");
        }
        return displayOrder;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private List<GalleryImageResponse> toResponseList(Page<GalleryImage> images) {
        return images.getContent().stream()
                .map(this::toResponse)
                .toList();
    }

    private GalleryImageResponse toResponse(GalleryImage image) {
        return new GalleryImageResponse(
                image.getId(),
                image.getTitle(),
                image.getDescription(),
                image.getCategory(),
                image.getImageUrl(),
                image.getDriveFileId(),
                image.isFeatured(),
                image.isPublished(),
                image.getDisplayOrder(),
                image.getCreatedAt(),
                image.getUpdatedAt(),
                image.getMediaType(),
                image.getStorageProvider(),
                image.getCloudinaryPublicId(),
                image.getFormat(),
                image.getOriginalFilename()
        );
    }
}
