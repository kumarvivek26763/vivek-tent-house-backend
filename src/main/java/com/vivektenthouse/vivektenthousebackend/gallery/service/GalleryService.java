package com.vivektenthouse.vivektenthousebackend.gallery.service;

import com.vivektenthouse.vivektenthousebackend.gallery.dto.GalleryImageRequest;
import com.vivektenthouse.vivektenthousebackend.gallery.dto.GalleryImageResponse;
import com.vivektenthouse.vivektenthousebackend.gallery.dto.GalleryImageUpdateRequest;
import com.vivektenthouse.vivektenthousebackend.gallery.entity.GalleryImage;
import com.vivektenthouse.vivektenthousebackend.gallery.enums.GalleryCategory;
import com.vivektenthouse.vivektenthousebackend.gallery.exception.InvalidGalleryRequestException;
import com.vivektenthouse.vivektenthousebackend.gallery.repository.GalleryRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class GalleryService {

    private static final int MAX_PAGE_SIZE = 100;

    private final GalleryRepository galleryRepository;

    public GalleryService(GalleryRepository galleryRepository) {
        this.galleryRepository = galleryRepository;
    }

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
        String fileId = GoogleDriveUrlParser.extractFileId(request.getImageUrl());

        image.setTitle(title);
        image.setDescription(trimToNull(request.getDescription()));
        image.setCategory(category);
        image.setDriveFileId(fileId);
        image.setImageUrl(GoogleDriveUrlParser.buildDisplayUrl(fileId));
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
                image.getUpdatedAt()
        );
    }
}
