package com.vivektenthouse.vivektenthousebackend.dashboard.dto;

import java.math.BigDecimal;

public class PopularServiceResponse {

    private Long serviceId;
    private String serviceName;
    private String category;
    private long bookingCount;
    private long totalQuantity;
    private BigDecimal totalValue;

    public PopularServiceResponse() {
    }

    public PopularServiceResponse(Long serviceId, String serviceName, String category,
                                  long bookingCount, long totalQuantity, BigDecimal totalValue) {
        this.serviceId = serviceId;
        this.serviceName = serviceName;
        this.category = category;
        this.bookingCount = bookingCount;
        this.totalQuantity = totalQuantity;
        this.totalValue = totalValue;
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

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public long getBookingCount() {
        return bookingCount;
    }

    public void setBookingCount(long bookingCount) {
        this.bookingCount = bookingCount;
    }

    public long getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(long totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

    public BigDecimal getTotalValue() {
        return totalValue;
    }

    public void setTotalValue(BigDecimal totalValue) {
        this.totalValue = totalValue;
    }
}
