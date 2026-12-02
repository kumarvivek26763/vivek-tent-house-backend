package com.vivektenthouse.vivektenthousebackend.dashboard.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class BookingMonthlyResponse {

    private String label;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private long bookingCount;
    private BigDecimal totalValue;

    public BookingMonthlyResponse() {
    }

    public BookingMonthlyResponse(String label, LocalDate periodStart, LocalDate periodEnd,
                                  long bookingCount, BigDecimal totalValue) {
        this.label = label;
        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
        this.bookingCount = bookingCount;
        this.totalValue = totalValue;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public LocalDate getPeriodStart() {
        return periodStart;
    }

    public void setPeriodStart(LocalDate periodStart) {
        this.periodStart = periodStart;
    }

    public LocalDate getPeriodEnd() {
        return periodEnd;
    }

    public void setPeriodEnd(LocalDate periodEnd) {
        this.periodEnd = periodEnd;
    }

    public long getBookingCount() {
        return bookingCount;
    }

    public void setBookingCount(long bookingCount) {
        this.bookingCount = bookingCount;
    }

    public BigDecimal getTotalValue() {
        return totalValue;
    }

    public void setTotalValue(BigDecimal totalValue) {
        this.totalValue = totalValue;
    }
}
