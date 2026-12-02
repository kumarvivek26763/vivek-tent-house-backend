package com.vivektenthouse.vivektenthousebackend.dashboard.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ProfitLossResponse {

    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal cashReceivedRevenue;
    private BigDecimal paidBusinessExpenses;
    private BigDecimal netOperatingProfit;
    private BigDecimal pendingCustomerPayments;
    private BigDecimal unpaidBusinessExpenses;
    private String basis;

    public ProfitLossResponse() {
    }

    public ProfitLossResponse(LocalDate startDate, LocalDate endDate,
                              BigDecimal cashReceivedRevenue, BigDecimal paidBusinessExpenses,
                              BigDecimal netOperatingProfit, BigDecimal pendingCustomerPayments,
                              BigDecimal unpaidBusinessExpenses, String basis) {
        this.startDate = startDate;
        this.endDate = endDate;
        this.cashReceivedRevenue = cashReceivedRevenue;
        this.paidBusinessExpenses = paidBusinessExpenses;
        this.netOperatingProfit = netOperatingProfit;
        this.pendingCustomerPayments = pendingCustomerPayments;
        this.unpaidBusinessExpenses = unpaidBusinessExpenses;
        this.basis = basis;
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

    public BigDecimal getCashReceivedRevenue() {
        return cashReceivedRevenue;
    }

    public void setCashReceivedRevenue(BigDecimal cashReceivedRevenue) {
        this.cashReceivedRevenue = cashReceivedRevenue;
    }

    public BigDecimal getPaidBusinessExpenses() {
        return paidBusinessExpenses;
    }

    public void setPaidBusinessExpenses(BigDecimal paidBusinessExpenses) {
        this.paidBusinessExpenses = paidBusinessExpenses;
    }

    public BigDecimal getNetOperatingProfit() {
        return netOperatingProfit;
    }

    public void setNetOperatingProfit(BigDecimal netOperatingProfit) {
        this.netOperatingProfit = netOperatingProfit;
    }

    public BigDecimal getPendingCustomerPayments() {
        return pendingCustomerPayments;
    }

    public void setPendingCustomerPayments(BigDecimal pendingCustomerPayments) {
        this.pendingCustomerPayments = pendingCustomerPayments;
    }

    public BigDecimal getUnpaidBusinessExpenses() {
        return unpaidBusinessExpenses;
    }

    public void setUnpaidBusinessExpenses(BigDecimal unpaidBusinessExpenses) {
        this.unpaidBusinessExpenses = unpaidBusinessExpenses;
    }

    public String getBasis() {
        return basis;
    }

    public void setBasis(String basis) {
        this.basis = basis;
    }
}
