package com.vivektenthouse.vivektenthousebackend.expense.dto;

import com.vivektenthouse.vivektenthousebackend.expense.enums.ExpenseCategory;

import java.math.BigDecimal;

public class ExpenseCategorySummary {

    private ExpenseCategory category;
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
    private BigDecimal pendingAmount;
    private long expenseCount;

    public ExpenseCategorySummary() {
    }

    public ExpenseCategorySummary(ExpenseCategory category, BigDecimal totalAmount, BigDecimal paidAmount,
                                  BigDecimal pendingAmount, long expenseCount) {
        this.category = category;
        this.totalAmount = totalAmount;
        this.paidAmount = paidAmount;
        this.pendingAmount = pendingAmount;
        this.expenseCount = expenseCount;
    }

    public ExpenseCategory getCategory() {
        return category;
    }

    public void setCategory(ExpenseCategory category) {
        this.category = category;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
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

    public long getExpenseCount() {
        return expenseCount;
    }

    public void setExpenseCount(long expenseCount) {
        this.expenseCount = expenseCount;
    }
}
