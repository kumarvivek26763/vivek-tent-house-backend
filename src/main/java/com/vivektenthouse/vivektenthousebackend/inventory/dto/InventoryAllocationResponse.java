package com.vivektenthouse.vivektenthousebackend.inventory.dto;

import com.vivektenthouse.vivektenthousebackend.inventory.enums.AllocationStatus;

import java.time.LocalDateTime;

public class InventoryAllocationResponse {

    private Long id;
    private Long bookingId;
    private String bookingNumber;
    private Long inventoryItemId;
    private String inventoryItemName;
    private Integer allocatedQuantity;
    private Integer returnedQuantity;
    private Integer damagedQuantity;
    private Integer lostQuantity;
    private Integer outstandingQuantity;
    private AllocationStatus allocationStatus;
    private LocalDateTime allocatedAt;
    private LocalDateTime returnedAt;
    private String notes;

    public InventoryAllocationResponse() {
    }

    public InventoryAllocationResponse(Long id, Long bookingId, String bookingNumber, Long inventoryItemId,
                                       String inventoryItemName, Integer allocatedQuantity,
                                       Integer returnedQuantity, Integer damagedQuantity, Integer lostQuantity,
                                       Integer outstandingQuantity, AllocationStatus allocationStatus,
                                       LocalDateTime allocatedAt, LocalDateTime returnedAt, String notes) {
        this.id = id;
        this.bookingId = bookingId;
        this.bookingNumber = bookingNumber;
        this.inventoryItemId = inventoryItemId;
        this.inventoryItemName = inventoryItemName;
        this.allocatedQuantity = allocatedQuantity;
        this.returnedQuantity = returnedQuantity;
        this.damagedQuantity = damagedQuantity;
        this.lostQuantity = lostQuantity;
        this.outstandingQuantity = outstandingQuantity;
        this.allocationStatus = allocationStatus;
        this.allocatedAt = allocatedAt;
        this.returnedAt = returnedAt;
        this.notes = notes;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public String getBookingNumber() {
        return bookingNumber;
    }

    public void setBookingNumber(String bookingNumber) {
        this.bookingNumber = bookingNumber;
    }

    public Long getInventoryItemId() {
        return inventoryItemId;
    }

    public void setInventoryItemId(Long inventoryItemId) {
        this.inventoryItemId = inventoryItemId;
    }

    public String getInventoryItemName() {
        return inventoryItemName;
    }

    public void setInventoryItemName(String inventoryItemName) {
        this.inventoryItemName = inventoryItemName;
    }

    public Integer getAllocatedQuantity() {
        return allocatedQuantity;
    }

    public void setAllocatedQuantity(Integer allocatedQuantity) {
        this.allocatedQuantity = allocatedQuantity;
    }

    public Integer getReturnedQuantity() {
        return returnedQuantity;
    }

    public void setReturnedQuantity(Integer returnedQuantity) {
        this.returnedQuantity = returnedQuantity;
    }

    public Integer getDamagedQuantity() {
        return damagedQuantity;
    }

    public void setDamagedQuantity(Integer damagedQuantity) {
        this.damagedQuantity = damagedQuantity;
    }

    public Integer getLostQuantity() {
        return lostQuantity;
    }

    public void setLostQuantity(Integer lostQuantity) {
        this.lostQuantity = lostQuantity;
    }

    public Integer getOutstandingQuantity() {
        return outstandingQuantity;
    }

    public void setOutstandingQuantity(Integer outstandingQuantity) {
        this.outstandingQuantity = outstandingQuantity;
    }

    public AllocationStatus getAllocationStatus() {
        return allocationStatus;
    }

    public void setAllocationStatus(AllocationStatus allocationStatus) {
        this.allocationStatus = allocationStatus;
    }

    public LocalDateTime getAllocatedAt() {
        return allocatedAt;
    }

    public void setAllocatedAt(LocalDateTime allocatedAt) {
        this.allocatedAt = allocatedAt;
    }

    public LocalDateTime getReturnedAt() {
        return returnedAt;
    }

    public void setReturnedAt(LocalDateTime returnedAt) {
        this.returnedAt = returnedAt;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
