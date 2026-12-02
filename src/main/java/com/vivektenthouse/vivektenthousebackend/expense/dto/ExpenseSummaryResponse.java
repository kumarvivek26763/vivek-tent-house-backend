package com.vivektenthouse.vivektenthousebackend.expense.dto;

import java.math.BigDecimal;
import java.util.List;

public class ExpenseSummaryResponse {

    private BigDecimal totalAmount;
    private BigDecimal totalPaid;
    private BigDecimal totalPending;
    private long totalExpenseCount;
    private long paidExpenseCount;
    private long pendingExpenseCount;
    private long cancelledExpenseCount;
    private List<ExpenseCategorySummary> categoryBreakdown;

    public ExpenseSummaryResponse() {
    }

    public ExpenseSummaryResponse(BigDecimal totalAmount, BigDecimal totalPaid, BigDecimal totalPending,
                                  long totalExpenseCount, long paidExpenseCount, long pendingExpenseCount,
                                  long cancelledExpenseCount, List<ExpenseCategorySummary> categoryBreakdown) {
        this.totalAmount = totalAmount;
        this.totalPaid = totalPaid;
        this.totalPending = totalPending;
        this.totalExpenseCount = totalExpenseCount;
        this.paidExpenseCount = paidExpenseCount;
        this.pendingExpenseCount = pendingExpenseCount;
        this.cancelledExpenseCount = cancelledExpenseCount;
        this.categoryBreakdown = categoryBreakdown;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public BigDecimal getTotalPaid() {
        return totalPaid;
    }

    public void setTotalPaid(BigDecimal totalPaid) {
        this.totalPaid = totalPaid;
    }

    public BigDecimal getTotalPending() {
        return totalPending;
    }

    public void setTotalPending(BigDecimal totalPending) {
        this.totalPending = totalPending;
    }

    public long getTotalExpenseCount() {
        return totalExpenseCount;
    }

    public void setTotalExpenseCount(long totalExpenseCount) {
        this.totalExpenseCount = totalExpenseCount;
    }

    public long getPaidExpenseCount() {
        return paidExpenseCount;
    }

    public void setPaidExpenseCount(long paidExpenseCount) {
        this.paidExpenseCount = paidExpenseCount;
    }

    public long getPendingExpenseCount() {
        return pendingExpenseCount;
    }

    public void setPendingExpenseCount(long pendingExpenseCount) {
        this.pendingExpenseCount = pendingExpenseCount;
    }

    public long getCancelledExpenseCount() {
        return cancelledExpenseCount;
    }

    public void setCancelledExpenseCount(long cancelledExpenseCount) {
        this.cancelledExpenseCount = cancelledExpenseCount;
    }

    public List<ExpenseCategorySummary> getCategoryBreakdown() {
        return categoryBreakdown;
    }

    public void setCategoryBreakdown(List<ExpenseCategorySummary> categoryBreakdown) {
        this.categoryBreakdown = categoryBreakdown;
    }
}
