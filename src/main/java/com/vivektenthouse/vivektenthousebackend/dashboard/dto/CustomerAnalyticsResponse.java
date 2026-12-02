package com.vivektenthouse.vivektenthousebackend.dashboard.dto;

import java.math.BigDecimal;
import java.util.List;

public class CustomerAnalyticsResponse {

    private long totalCustomers;
    private long repeatCustomers;
    private BigDecimal repeatCustomerRate;
    private long newCustomersThisMonth;
    private List<ChartDataResponse> newCustomersByMonth;

    public CustomerAnalyticsResponse() {
    }

    public CustomerAnalyticsResponse(long totalCustomers, long repeatCustomers,
                                     BigDecimal repeatCustomerRate, long newCustomersThisMonth,
                                     List<ChartDataResponse> newCustomersByMonth) {
        this.totalCustomers = totalCustomers;
        this.repeatCustomers = repeatCustomers;
        this.repeatCustomerRate = repeatCustomerRate;
        this.newCustomersThisMonth = newCustomersThisMonth;
        this.newCustomersByMonth = newCustomersByMonth;
    }

    public long getTotalCustomers() {
        return totalCustomers;
    }

    public void setTotalCustomers(long totalCustomers) {
        this.totalCustomers = totalCustomers;
    }

    public long getRepeatCustomers() {
        return repeatCustomers;
    }

    public void setRepeatCustomers(long repeatCustomers) {
        this.repeatCustomers = repeatCustomers;
    }

    public BigDecimal getRepeatCustomerRate() {
        return repeatCustomerRate;
    }

    public void setRepeatCustomerRate(BigDecimal repeatCustomerRate) {
        this.repeatCustomerRate = repeatCustomerRate;
    }

    public long getNewCustomersThisMonth() {
        return newCustomersThisMonth;
    }

    public void setNewCustomersThisMonth(long newCustomersThisMonth) {
        this.newCustomersThisMonth = newCustomersThisMonth;
    }

    public List<ChartDataResponse> getNewCustomersByMonth() {
        return newCustomersByMonth;
    }

    public void setNewCustomersByMonth(List<ChartDataResponse> newCustomersByMonth) {
        this.newCustomersByMonth = newCustomersByMonth;
    }
}
