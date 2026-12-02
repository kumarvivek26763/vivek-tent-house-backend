package com.vivektenthouse.vivektenthousebackend.booking.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class BookingServiceRequest {

    @NotNull
    private Long serviceId;

    @DecimalMin(value = "0.00", message = "agreedPrice must be zero or greater")
    @Digits(integer = 10, fraction = 2, message = "agreedPrice must have at most 10 integer digits and 2 decimals")
    private BigDecimal agreedPrice;

    @NotNull
    @Min(value = 1, message = "quantity must be at least 1")
    private Integer quantity;

    public BookingServiceRequest() {
    }

    public Long getServiceId() {
        return serviceId;
    }

    public void setServiceId(Long serviceId) {
        this.serviceId = serviceId;
    }

    public BigDecimal getAgreedPrice() {
        return agreedPrice;
    }

    public void setAgreedPrice(BigDecimal agreedPrice) {
        this.agreedPrice = agreedPrice;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
