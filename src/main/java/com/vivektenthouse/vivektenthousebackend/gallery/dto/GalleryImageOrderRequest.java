package com.vivektenthouse.vivektenthousebackend.gallery.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class GalleryImageOrderRequest {

    @NotNull(message = "displayOrder is required")
    @Min(value = 0, message = "displayOrder must be greater than or equal to 0")
    private Integer displayOrder;

    public GalleryImageOrderRequest() {
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }
}
