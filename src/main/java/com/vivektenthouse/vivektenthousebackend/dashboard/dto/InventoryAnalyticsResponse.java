package com.vivektenthouse.vivektenthousebackend.dashboard.dto;

public class InventoryAnalyticsResponse {

    private long totalItems;
    private long totalQuantity;
    private long availableQuantity;
    private long allocatedQuantity;
    private long damagedQuantity;
    private long lostQuantity;
    private long lowStockItems;
    private long activeAllocations;

    public InventoryAnalyticsResponse() {
    }

    public InventoryAnalyticsResponse(long totalItems, long totalQuantity, long availableQuantity,
                                      long allocatedQuantity, long damagedQuantity, long lostQuantity,
                                      long lowStockItems, long activeAllocations) {
        this.totalItems = totalItems;
        this.totalQuantity = totalQuantity;
        this.availableQuantity = availableQuantity;
        this.allocatedQuantity = allocatedQuantity;
        this.damagedQuantity = damagedQuantity;
        this.lostQuantity = lostQuantity;
        this.lowStockItems = lowStockItems;
        this.activeAllocations = activeAllocations;
    }

    public long getTotalItems() {
        return totalItems;
    }

    public void setTotalItems(long totalItems) {
        this.totalItems = totalItems;
    }

    public long getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(long totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

    public long getAvailableQuantity() {
        return availableQuantity;
    }

    public void setAvailableQuantity(long availableQuantity) {
        this.availableQuantity = availableQuantity;
    }

    public long getAllocatedQuantity() {
        return allocatedQuantity;
    }

    public void setAllocatedQuantity(long allocatedQuantity) {
        this.allocatedQuantity = allocatedQuantity;
    }

    public long getDamagedQuantity() {
        return damagedQuantity;
    }

    public void setDamagedQuantity(long damagedQuantity) {
        this.damagedQuantity = damagedQuantity;
    }

    public long getLostQuantity() {
        return lostQuantity;
    }

    public void setLostQuantity(long lostQuantity) {
        this.lostQuantity = lostQuantity;
    }

    public long getLowStockItems() {
        return lowStockItems;
    }

    public void setLowStockItems(long lowStockItems) {
        this.lowStockItems = lowStockItems;
    }

    public long getActiveAllocations() {
        return activeAllocations;
    }

    public void setActiveAllocations(long activeAllocations) {
        this.activeAllocations = activeAllocations;
    }
}
