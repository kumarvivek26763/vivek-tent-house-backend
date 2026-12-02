package com.vivektenthouse.vivektenthousebackend.dashboard.dto;

import java.math.BigDecimal;

public class ExpenseCategoryBreakdownResponse {

    private String category;
    private BigDecimal paidAmount;
    private BigDecimal pendingAmount;
    private BigDecimal totalAmount;
    private long expenseCount;

    public ExpenseCategoryBreakdownResponse() {
    }

    public ExpenseCategoryBreakdownResponse(String category, BigDecimal paidAmount,
                                            BigDecimal pendingAmount, BigDecimal totalAmount,
                                            long expenseCount) {
        this.category = category;
        this.paidAmount = paidAmount;
        this.pendingAmount = pendingAmount;
        this.totalAmount = totalAmount;
        this.expenseCount = expenseCount;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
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
