package com.vivektenthouse.vivektenthousebackend.invoice.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public class InvoiceFromBookingRequest {

    private LocalDate invoiceDate;

    private LocalDate dueDate;

    @DecimalMin(value = "0.00", message = "Discount amount must not be negative")
    @Digits(integer = 10, fraction = 2,
            message = "Discount amount must have at most 10 integer digits and 2 decimal places")
    private BigDecimal discountAmount;

    @DecimalMin(value = "0.00", message = "Tax amount must not be negative")
    @Digits(integer = 10, fraction = 2,
            message = "Tax amount must have at most 10 integer digits and 2 decimal places")
    private BigDecimal taxAmount;

    @Size(max = 5000, message = "Notes must not exceed 5000 characters")
    private String notes;

    public InvoiceFromBookingRequest() {
    }

    public LocalDate getInvoiceDate() {
        return invoiceDate;
    }

    public void setInvoiceDate(LocalDate invoiceDate) {
        this.invoiceDate = invoiceDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }

    public BigDecimal getTaxAmount() {
        return taxAmount;
    }

    public void setTaxAmount(BigDecimal taxAmount) {
        this.taxAmount = taxAmount;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
