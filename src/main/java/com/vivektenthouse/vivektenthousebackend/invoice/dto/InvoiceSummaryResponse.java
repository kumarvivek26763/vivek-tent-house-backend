package com.vivektenthouse.vivektenthousebackend.invoice.dto;

import java.math.BigDecimal;

public class InvoiceSummaryResponse {

    private long totalInvoices;
    private long draftCount;
    private long issuedCount;
    private long partiallyPaidCount;
    private long paidCount;
    private long overdueCount;
    private long cancelledCount;
    private long outstandingInvoiceCount;
    private BigDecimal totalInvoicedAmount;
    private BigDecimal totalPaidAmount;
    private BigDecimal totalOutstandingAmount;

    public InvoiceSummaryResponse() {
    }

    public InvoiceSummaryResponse(long totalInvoices, long draftCount, long issuedCount,
                                  long partiallyPaidCount, long paidCount, long overdueCount,
                                  long cancelledCount, long outstandingInvoiceCount,
                                  BigDecimal totalInvoicedAmount, BigDecimal totalPaidAmount,
                                  BigDecimal totalOutstandingAmount) {
        this.totalInvoices = totalInvoices;
        this.draftCount = draftCount;
        this.issuedCount = issuedCount;
        this.partiallyPaidCount = partiallyPaidCount;
        this.paidCount = paidCount;
        this.overdueCount = overdueCount;
        this.cancelledCount = cancelledCount;
        this.outstandingInvoiceCount = outstandingInvoiceCount;
        this.totalInvoicedAmount = totalInvoicedAmount;
        this.totalPaidAmount = totalPaidAmount;
        this.totalOutstandingAmount = totalOutstandingAmount;
    }

    public long getTotalInvoices() {
        return totalInvoices;
    }

    public void setTotalInvoices(long totalInvoices) {
        this.totalInvoices = totalInvoices;
    }

    public long getDraftCount() {
        return draftCount;
    }

    public void setDraftCount(long draftCount) {
        this.draftCount = draftCount;
    }

    public long getIssuedCount() {
        return issuedCount;
    }

    public void setIssuedCount(long issuedCount) {
        this.issuedCount = issuedCount;
    }

    public long getPartiallyPaidCount() {
        return partiallyPaidCount;
    }

    public void setPartiallyPaidCount(long partiallyPaidCount) {
        this.partiallyPaidCount = partiallyPaidCount;
    }

    public long getPaidCount() {
        return paidCount;
    }

    public void setPaidCount(long paidCount) {
        this.paidCount = paidCount;
    }

    public long getOverdueCount() {
        return overdueCount;
    }

    public void setOverdueCount(long overdueCount) {
        this.overdueCount = overdueCount;
    }

    public long getCancelledCount() {
        return cancelledCount;
    }

    public void setCancelledCount(long cancelledCount) {
        this.cancelledCount = cancelledCount;
    }

    public long getOutstandingInvoiceCount() {
        return outstandingInvoiceCount;
    }

    public void setOutstandingInvoiceCount(long outstandingInvoiceCount) {
        this.outstandingInvoiceCount = outstandingInvoiceCount;
    }

    public BigDecimal getTotalInvoicedAmount() {
        return totalInvoicedAmount;
    }

    public void setTotalInvoicedAmount(BigDecimal totalInvoicedAmount) {
        this.totalInvoicedAmount = totalInvoicedAmount;
    }

    public BigDecimal getTotalPaidAmount() {
        return totalPaidAmount;
    }

    public void setTotalPaidAmount(BigDecimal totalPaidAmount) {
        this.totalPaidAmount = totalPaidAmount;
    }

    public BigDecimal getTotalOutstandingAmount() {
        return totalOutstandingAmount;
    }

    public void setTotalOutstandingAmount(BigDecimal totalOutstandingAmount) {
        this.totalOutstandingAmount = totalOutstandingAmount;
    }
}
