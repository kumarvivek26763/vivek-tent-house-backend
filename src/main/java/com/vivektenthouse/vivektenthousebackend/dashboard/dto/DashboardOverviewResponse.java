package com.vivektenthouse.vivektenthousebackend.dashboard.dto;

import java.math.BigDecimal;

public class DashboardOverviewResponse {

    private long totalCustomers;
    private long totalBookings;
    private long activeStaff;
    private long totalInventoryItems;
    private long totalInvoices;
    private BigDecimal totalRevenue;
    private BigDecimal paidRevenue;
    private BigDecimal pendingPayments;
    private BigDecimal totalExpenses;
    private BigDecimal pendingExpenses;
    private BigDecimal outstandingInvoiceAmount;
    private long inventoryLowStockItems;
    private long pendingEnquiries;
    private long confirmedBookings;
    private long completedBookings;

    public DashboardOverviewResponse() {
    }

    public DashboardOverviewResponse(long totalCustomers, long totalBookings, long activeStaff,
                                     long totalInventoryItems, long totalInvoices,
                                     BigDecimal totalRevenue, BigDecimal paidRevenue,
                                     BigDecimal pendingPayments, BigDecimal totalExpenses,
                                     BigDecimal pendingExpenses, BigDecimal outstandingInvoiceAmount,
                                     long inventoryLowStockItems, long pendingEnquiries,
                                     long confirmedBookings, long completedBookings) {
        this.totalCustomers = totalCustomers;
        this.totalBookings = totalBookings;
        this.activeStaff = activeStaff;
        this.totalInventoryItems = totalInventoryItems;
        this.totalInvoices = totalInvoices;
        this.totalRevenue = totalRevenue;
        this.paidRevenue = paidRevenue;
        this.pendingPayments = pendingPayments;
        this.totalExpenses = totalExpenses;
        this.pendingExpenses = pendingExpenses;
        this.outstandingInvoiceAmount = outstandingInvoiceAmount;
        this.inventoryLowStockItems = inventoryLowStockItems;
        this.pendingEnquiries = pendingEnquiries;
        this.confirmedBookings = confirmedBookings;
        this.completedBookings = completedBookings;
    }

    public long getTotalCustomers() {
        return totalCustomers;
    }

    public void setTotalCustomers(long totalCustomers) {
        this.totalCustomers = totalCustomers;
    }

    public long getTotalBookings() {
        return totalBookings;
    }

    public void setTotalBookings(long totalBookings) {
        this.totalBookings = totalBookings;
    }

    public long getActiveStaff() {
        return activeStaff;
    }

    public void setActiveStaff(long activeStaff) {
        this.activeStaff = activeStaff;
    }

    public long getTotalInventoryItems() {
        return totalInventoryItems;
    }

    public void setTotalInventoryItems(long totalInventoryItems) {
        this.totalInventoryItems = totalInventoryItems;
    }

    public long getTotalInvoices() {
        return totalInvoices;
    }

    public void setTotalInvoices(long totalInvoices) {
        this.totalInvoices = totalInvoices;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public BigDecimal getPaidRevenue() {
        return paidRevenue;
    }

    public void setPaidRevenue(BigDecimal paidRevenue) {
        this.paidRevenue = paidRevenue;
    }

    public BigDecimal getPendingPayments() {
        return pendingPayments;
    }

    public void setPendingPayments(BigDecimal pendingPayments) {
        this.pendingPayments = pendingPayments;
    }

    public BigDecimal getTotalExpenses() {
        return totalExpenses;
    }

    public void setTotalExpenses(BigDecimal totalExpenses) {
        this.totalExpenses = totalExpenses;
    }

    public BigDecimal getPendingExpenses() {
        return pendingExpenses;
    }

    public void setPendingExpenses(BigDecimal pendingExpenses) {
        this.pendingExpenses = pendingExpenses;
    }

    public BigDecimal getOutstandingInvoiceAmount() {
        return outstandingInvoiceAmount;
    }

    public void setOutstandingInvoiceAmount(BigDecimal outstandingInvoiceAmount) {
        this.outstandingInvoiceAmount = outstandingInvoiceAmount;
    }

    public long getInventoryLowStockItems() {
        return inventoryLowStockItems;
    }

    public void setInventoryLowStockItems(long inventoryLowStockItems) {
        this.inventoryLowStockItems = inventoryLowStockItems;
    }

    public long getPendingEnquiries() {
        return pendingEnquiries;
    }

    public void setPendingEnquiries(long pendingEnquiries) {
        this.pendingEnquiries = pendingEnquiries;
    }

    public long getConfirmedBookings() {
        return confirmedBookings;
    }

    public void setConfirmedBookings(long confirmedBookings) {
        this.confirmedBookings = confirmedBookings;
    }

    public long getCompletedBookings() {
        return completedBookings;
    }

    public void setCompletedBookings(long completedBookings) {
        this.completedBookings = completedBookings;
    }
}
