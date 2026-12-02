package com.vivektenthouse.vivektenthousebackend.expense.dto;

import java.math.BigDecimal;

public class ExpenseMonthlySummaryResponse {

    private int year;
    private int month;
    private BigDecimal totalAmount;
    private BigDecimal totalPaid;
    private BigDecimal totalPending;
    private long expenseCount;

    public ExpenseMonthlySummaryResponse() {
    }

    public ExpenseMonthlySummaryResponse(int year, int month, BigDecimal totalAmount, BigDecimal totalPaid,
                                         BigDecimal totalPending, long expenseCount) {
        this.year = year;
        this.month = month;
        this.totalAmount = totalAmount;
        this.totalPaid = totalPaid;
        this.totalPending = totalPending;
        this.expenseCount = expenseCount;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public int getMonth() {
        return month;
    }

    public void setMonth(int month) {
        this.month = month;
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

    public long getExpenseCount() {
        return expenseCount;
    }

    public void setExpenseCount(long expenseCount) {
        this.expenseCount = expenseCount;
    }
}
