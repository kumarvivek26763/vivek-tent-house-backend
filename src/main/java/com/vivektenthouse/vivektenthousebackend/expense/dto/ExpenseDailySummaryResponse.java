package com.vivektenthouse.vivektenthousebackend.expense.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ExpenseDailySummaryResponse {

    private LocalDate date;
    private BigDecimal totalAmount;
    private BigDecimal totalPaid;
    private BigDecimal totalPending;
    private long expenseCount;

    public ExpenseDailySummaryResponse() {
    }

    public ExpenseDailySummaryResponse(LocalDate date, BigDecimal totalAmount, BigDecimal totalPaid,
                                       BigDecimal totalPending, long expenseCount) {
        this.date = date;
        this.totalAmount = totalAmount;
        this.totalPaid = totalPaid;
        this.totalPending = totalPending;
        this.expenseCount = expenseCount;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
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
