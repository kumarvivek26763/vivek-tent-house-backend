package com.vivektenthouse.vivektenthousebackend.inventory.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class InventoryAllocationRequest {

    @NotNull(message = "bookingId is required")
    private Long bookingId;

    @NotNull(message = "inventoryItemId is required")
    private Long inventoryItemId;

    @NotNull(message = "allocatedQuantity is required")
    @Min(value = 1, message = "allocatedQuantity must be at least 1")
    @Max(value = 1_000_000, message = "allocatedQuantity must not exceed 1000000")
    private Integer allocatedQuantity;

    @Size(max = 5000)
    private String notes;

    public InventoryAllocationRequest() {
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public Long getInventoryItemId() {
        return inventoryItemId;
    }

    public void setInventoryItemId(Long inventoryItemId) {
        this.inventoryItemId = inventoryItemId;
    }

    public Integer getAllocatedQuantity() {
        return allocatedQuantity;
    }

    public void setAllocatedQuantity(Integer allocatedQuantity) {
        this.allocatedQuantity = allocatedQuantity;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
