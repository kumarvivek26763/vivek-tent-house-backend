package com.vivektenthouse.vivektenthousebackend.invoice.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class InvoiceItemRequest {

    @NotBlank(message = "Item description is required")
    @Size(max = 255, message = "Item description must not exceed 255 characters")
    private String description;

    @NotNull(message = "Item quantity is required")
    @Min(value = 1, message = "Item quantity must be at least 1")
    private Integer quantity;

    @NotNull(message = "Item unit price is required")
    @DecimalMin(value = "0.00", message = "Item unit price must not be negative")
    @Digits(integer = 10, fraction = 2,
            message = "Item unit price must have at most 10 integer digits and 2 decimal places")
    private BigDecimal unitPrice;

    public InvoiceItemRequest() {
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }
}
