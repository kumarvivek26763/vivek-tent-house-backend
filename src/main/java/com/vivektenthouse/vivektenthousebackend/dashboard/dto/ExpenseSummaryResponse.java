package com.vivektenthouse.vivektenthousebackend.dashboard.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class ExpenseSummaryResponse {

    private String period;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal totalPaid;
    private BigDecimal totalPending;
    private BigDecimal totalExpenses;
    private long expenseCount;
    private List<ExpenseChartDataResponse> data;

    public ExpenseSummaryResponse() {
    }

    public ExpenseSummaryResponse(String period, LocalDate startDate, LocalDate endDate,
                                  BigDecimal totalPaid, BigDecimal totalPending,
                                  BigDecimal totalExpenses, long expenseCount,
                                  List<ExpenseChartDataResponse> data) {
        this.period = period;
        this.startDate = startDate;
        this.endDate = endDate;
        this.totalPaid = totalPaid;
        this.totalPending = totalPending;
        this.totalExpenses = totalExpenses;
        this.expenseCount = expenseCount;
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

    public BigDecimal getTotalExpenses() {
        return totalExpenses;
    }

    public void setTotalExpenses(BigDecimal totalExpenses) {
        this.totalExpenses = totalExpenses;
    }

    public long getExpenseCount() {
        return expenseCount;
    }

    public void setExpenseCount(long expenseCount) {
        this.expenseCount = expenseCount;
    }

    public List<ExpenseChartDataResponse> getData() {
        return data;
    }

    public void setData(List<ExpenseChartDataResponse> data) {
        this.data = data;
    }
}
