package com.vivektenthouse.vivektenthousebackend.dashboard.dto;

public class LowStockItemResponse {

    private Long id;
    private String name;
    private String category;
    private int availableQuantity;
    private int lowStockThreshold;
    private String unit;

    public LowStockItemResponse() {
    }

    public LowStockItemResponse(Long id, String name, String category, int availableQuantity,
                                int lowStockThreshold, String unit) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.availableQuantity = availableQuantity;
        this.lowStockThreshold = lowStockThreshold;
        this.unit = unit;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getAvailableQuantity() {
        return availableQuantity;
    }

    public void setAvailableQuantity(int availableQuantity) {
        this.availableQuantity = availableQuantity;
    }

    public int getLowStockThreshold() {
        return lowStockThreshold;
    }

    public void setLowStockThreshold(int lowStockThreshold) {
        this.lowStockThreshold = lowStockThreshold;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }
}
