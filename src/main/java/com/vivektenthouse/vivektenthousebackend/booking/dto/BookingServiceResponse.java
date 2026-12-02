package com.vivektenthouse.vivektenthousebackend.booking.dto;

import java.math.BigDecimal;

public class BookingServiceResponse {

    private Long id;
    private Long serviceId;
    private String serviceName;
    private String serviceCategory;
    private BigDecimal agreedPrice;
    private Integer quantity;
    private BigDecimal subtotal;

    public BookingServiceResponse() {
    }

    public BookingServiceResponse(Long id, Long serviceId, String serviceName, String serviceCategory,
                                  BigDecimal agreedPrice, Integer quantity, BigDecimal subtotal) {
        this.id = id;
        this.serviceId = serviceId;
        this.serviceName = serviceName;
        this.serviceCategory = serviceCategory;
        this.agreedPrice = agreedPrice;
        this.quantity = quantity;
        this.subtotal = subtotal;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getServiceId() {
        return serviceId;
    }

    public void setServiceId(Long serviceId) {
        this.serviceId = serviceId;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getServiceCategory() {
        return serviceCategory;
    }

    public void setServiceCategory(String serviceCategory) {
        this.serviceCategory = serviceCategory;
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

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
}
