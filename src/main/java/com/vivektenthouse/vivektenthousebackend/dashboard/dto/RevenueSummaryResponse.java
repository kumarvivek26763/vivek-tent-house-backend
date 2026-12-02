package com.vivektenthouse.vivektenthousebackend.dashboard.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class RevenueSummaryResponse {

    private String period;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal totalRevenue;
    private long paymentCount;
    private List<ChartDataResponse> data;

    public RevenueSummaryResponse() {
    }

    public RevenueSummaryResponse(String period, LocalDate startDate, LocalDate endDate,
                                  BigDecimal totalRevenue, long paymentCount,
                                  List<ChartDataResponse> data) {
        this.period = period;
        this.startDate = startDate;
        this.endDate = endDate;
        this.totalRevenue = totalRevenue;
        this.paymentCount = paymentCount;
        this.data = data;
    }

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public long getPaymentCount() {
        return paymentCount;
    }

    public void setPaymentCount(long paymentCount) {
        this.paymentCount = paymentCount;
    }

    public List<ChartDataResponse> getData() {
        return data;
    }

    public void setData(List<ChartDataResponse> data) {
        this.data = data;
    }
}
