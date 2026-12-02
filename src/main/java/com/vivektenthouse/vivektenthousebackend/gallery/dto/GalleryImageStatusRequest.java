package com.vivektenthouse.vivektenthousebackend.gallery.dto;

import jakarta.validation.constraints.NotNull;

public class GalleryImageStatusRequest {

    @NotNull(message = "featured is required")
    private Boolean featured;

    public GalleryImageStatusRequest() {
    }

    public Boolean getFeatured() {
        return featured;
    }

    public void setFeatured(Boolean featured) {
        this.featured = featured;
    }
}
