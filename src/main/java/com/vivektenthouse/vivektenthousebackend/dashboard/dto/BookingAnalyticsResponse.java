package com.vivektenthouse.vivektenthousebackend.dashboard.dto;

import java.math.BigDecimal;
import java.util.List;

public class BookingAnalyticsResponse {

    private long totalBookings;
    private long pendingBookings;
    private long confirmedBookings;
    private long completedBookings;
    private long cancelledBookings;
    private BigDecimal totalBookingValue;
    private List<PopularServiceResponse> popularServices;

    public BookingAnalyticsResponse() {
    }

    public BookingAnalyticsResponse(long totalBookings, long pendingBookings,
                                    long confirmedBookings, long completedBookings,
                                    long cancelledBookings, BigDecimal totalBookingValue,
                                    List<PopularServiceResponse> popularServices) {
        this.totalBookings = totalBookings;
        this.pendingBookings = pendingBookings;
        this.confirmedBookings = confirmedBookings;
        this.completedBookings = completedBookings;
        this.cancelledBookings = cancelledBookings;
        this.totalBookingValue = totalBookingValue;
        this.popularServices = popularServices;
    }

    public long getTotalBookings() {
        return totalBookings;
    }

    public void setTotalBookings(long totalBookings) {
        this.totalBookings = totalBookings;
    }

    public long getPendingBookings() {
        return pendingBookings;
    }

    public void setPendingBookings(long pendingBookings) {
        this.pendingBookings = pendingBookings;
    }

    public long getConfirmedBookings() {
        return confirmedBookings;
    }

    public void setConfirmedBookings(long confirmedBookings) {
        this.confirmedBookings = confirmedBookings;
    }

    public long getCompletedBookings() {
        return completedBookings;
    }

    public void setCompletedBookings(long completedBookings) {
        this.completedBookings = completedBookings;
    }

    public long getCancelledBookings() {
        return cancelledBookings;
    }

    public void setCancelledBookings(long cancelledBookings) {
        this.cancelledBookings = cancelledBookings;
    }

    public BigDecimal getTotalBookingValue() {
        return totalBookingValue;
    }

    public void setTotalBookingValue(BigDecimal totalBookingValue) {
        this.totalBookingValue = totalBookingValue;
    }

    public List<PopularServiceResponse> getPopularServices() {
        return popularServices;
    }

    public void setPopularServices(List<PopularServiceResponse> popularServices) {
        this.popularServices = popularServices;
    }
}
