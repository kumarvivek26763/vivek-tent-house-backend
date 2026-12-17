package com.vivektenthouse.vivektenthousebackend.gallery.dto;

import com.vivektenthouse.vivektenthousebackend.gallery.enums.GalleryCategory;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

/**
 * Multipart form for the Cloudinary upload endpoint. The existing JSON DTOs are unchanged;
 * they continue to accept legacy Google Drive URLs only.
 */
public class GalleryUploadRequest {

    @NotNull(message = "file is required")
    private MultipartFile file;

    @NotBlank(message = "title is required")
    @Size(max = 150, message = "title must not exceed 150 characters")
    private String title;

    @Size(max = 5000, message = "description must not exceed 5000 characters")
    private String description;

    @NotNull(message = "category is required")
    private GalleryCategory category;

    private Boolean featured;

    @Min(value = 0, message = "displayOrder must be greater than or equal to 0")
    private Integer displayOrder;

    public GalleryUploadRequest() {
    }

    public MultipartFile getFile() {
        return file;
    }

    public void setFile(MultipartFile file) {
        this.file = file;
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

    public Boolean getFeatured() {
        return featured;
    }

    public void setFeatured(Boolean featured) {
        this.featured = featured;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }
}
