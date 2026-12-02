package com.vivektenthouse.vivektenthousebackend.dashboard.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ExpenseChartDataResponse {

    private String label;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private BigDecimal paidAmount;
    private BigDecimal pendingAmount;
    private BigDecimal totalAmount;
    private long expenseCount;

    public ExpenseChartDataResponse() {
    }

    public ExpenseChartDataResponse(String label, LocalDate periodStart, LocalDate periodEnd,
                                    BigDecimal paidAmount, BigDecimal pendingAmount,
                                    BigDecimal totalAmount, long expenseCount) {
        this.label = label;
        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
        this.paidAmount = paidAmount;
        this.pendingAmount = pendingAmount;
        this.totalAmount = totalAmount;
        this.expenseCount = expenseCount;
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

    public BigDecimal getPaidAmount() {
        return paidAmount;
    }

    public void setPaidAmount(BigDecimal paidAmount) {
        this.paidAmount = paidAmount;
    }

    public BigDecimal getPendingAmount() {
        return pendingAmount;
    }

    public void setPendingAmount(BigDecimal pendingAmount) {
        this.pendingAmount = pendingAmount;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public long getExpenseCount() {
        return expenseCount;
    }

    public void setExpenseCount(long expenseCount) {
        this.expenseCount = expenseCount;
    }
}
