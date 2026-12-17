package com.vivektenthouse.vivektenthousebackend.gallery.dto;

import com.vivektenthouse.vivektenthousebackend.gallery.enums.GalleryCategory;
import com.vivektenthouse.vivektenthousebackend.gallery.enums.GalleryMediaType;
import com.vivektenthouse.vivektenthousebackend.gallery.enums.GalleryStorageProvider;

import java.time.LocalDateTime;

public class GalleryImageResponse {

    private Long id;
    private String title;
    private String description;
    private GalleryCategory category;
    private String imageUrl;
    private String driveFileId;
    private GalleryMediaType mediaType;
    private GalleryStorageProvider storageProvider;
    private String cloudinaryPublicId;
    private String format;
    private String originalFilename;
    private boolean featured;
    private boolean published;
    private int displayOrder;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public GalleryImageResponse() {
    }

    /** Original constructor kept for backward compatibility with existing callers. */
    public GalleryImageResponse(Long id, String title, String description, GalleryCategory category,
                                String imageUrl, String driveFileId, boolean featured, boolean published,
                                int displayOrder, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this(id, title, description, category, imageUrl, driveFileId, featured, published,
                displayOrder, createdAt, updatedAt, GalleryMediaType.IMAGE,
                GalleryStorageProvider.GOOGLE_DRIVE, null, null, null);
    }

    public GalleryImageResponse(Long id, String title, String description, GalleryCategory category,
                                String imageUrl, String driveFileId, boolean featured, boolean published,
                                int displayOrder, LocalDateTime createdAt, LocalDateTime updatedAt,
                                GalleryMediaType mediaType, GalleryStorageProvider storageProvider,
                                String cloudinaryPublicId, String format, String originalFilename) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.imageUrl = imageUrl;
        this.driveFileId = driveFileId;
        this.featured = featured;
        this.published = published;
        this.displayOrder = displayOrder;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.mediaType = mediaType;
        this.storageProvider = storageProvider;
        this.cloudinaryPublicId = cloudinaryPublicId;
        this.format = format;
        this.originalFilename = originalFilename;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public GalleryCategory getCategory() {
        return category;
    }

    public void setCategory(GalleryCategory category) {
        this.category = category;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getDriveFileId() {
        return driveFileId;
    }

    public void setDriveFileId(String driveFileId) {
        this.driveFileId = driveFileId;
    }

    public GalleryMediaType getMediaType() {
        return mediaType;
    }

    public void setMediaType(GalleryMediaType mediaType) {
        this.mediaType = mediaType;
    }

    public GalleryStorageProvider getStorageProvider() {
        return storageProvider;
    }

    public void setStorageProvider(GalleryStorageProvider storageProvider) {
        this.storageProvider = storageProvider;
    }

    public String getCloudinaryPublicId() {
        return cloudinaryPublicId;
    }

    public void setCloudinaryPublicId(String cloudinaryPublicId) {
        this.cloudinaryPublicId = cloudinaryPublicId;
    }

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = format;
    }

    public String getOriginalFilename() {
        return originalFilename;
    }

    public void setOriginalFilename(String originalFilename) {
        this.originalFilename = originalFilename;
    }

    public boolean isFeatured() {
        return featured;
    }

    public void setFeatured(boolean featured) {
        this.featured = featured;
    }

    public boolean isPublished() {
        return published;
    }

    public void setPublished(boolean published) {
        this.published = published;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(int displayOrder) {
        this.displayOrder = displayOrder;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
