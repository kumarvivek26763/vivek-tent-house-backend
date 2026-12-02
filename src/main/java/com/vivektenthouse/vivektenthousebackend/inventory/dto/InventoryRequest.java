package com.vivektenthouse.vivektenthousebackend.inventory.dto;

import com.vivektenthouse.vivektenthousebackend.inventory.enums.InventoryCondition;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class InventoryRequest {

    @NotBlank
    @Size(max = 150)
    private String name;

    @NotBlank
    @Size(max = 100)
    private String category;

    @Size(max = 5000)
    private String description;

    @NotNull(message = "totalQuantity is required")
    @Min(value = 1, message = "totalQuantity must be at least 1")
    @Max(value = 1_000_000, message = "totalQuantity must not exceed 1000000")
    private Integer totalQuantity;

    @Size(max = 30)
    private String unit;

    @NotNull(message = "lowStockThreshold is required")
    @Min(value = 0, message = "lowStockThreshold must not be negative")
    @Max(value = 1_000_000, message = "lowStockThreshold must not exceed 1000000")
    private Integer lowStockThreshold;

    private InventoryCondition conditionStatus;

    public InventoryRequest() {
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(Integer totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public Integer getLowStockThreshold() {
        return lowStockThreshold;
    }

    public void setLowStockThreshold(Integer lowStockThreshold) {
        this.lowStockThreshold = lowStockThreshold;
    }

    public InventoryCondition getConditionStatus() {
        return conditionStatus;
    }

    public void setConditionStatus(InventoryCondition conditionStatus) {
        this.conditionStatus = conditionStatus;
    }
}
