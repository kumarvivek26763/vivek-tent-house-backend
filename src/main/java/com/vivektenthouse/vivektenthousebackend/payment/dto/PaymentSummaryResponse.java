package com.vivektenthouse.vivektenthousebackend.payment.dto;

import com.vivektenthouse.vivektenthousebackend.payment.enums.PaymentSummaryStatus;

import java.math.BigDecimal;

public class PaymentSummaryResponse {

    private Long bookingId;
    private String bookingNumber;
    private BigDecimal bookingTotalAmount;
    private BigDecimal totalSuccessfulPayments;
    private BigDecimal remainingBalance;
    private PaymentSummaryStatus paymentStatus;

    public PaymentSummaryResponse() {
    }

    public PaymentSummaryResponse(Long bookingId, String bookingNumber, BigDecimal bookingTotalAmount,
                                  BigDecimal totalSuccessfulPayments, BigDecimal remainingBalance,
                                  PaymentSummaryStatus paymentStatus) {
        this.bookingId = bookingId;
        this.bookingNumber = bookingNumber;
        this.bookingTotalAmount = bookingTotalAmount;
        this.totalSuccessfulPayments = totalSuccessfulPayments;
        this.remainingBalance = remainingBalance;
        this.paymentStatus = paymentStatus;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public String getBookingNumber() {
        return bookingNumber;
    }

    public void setBookingNumber(String bookingNumber) {
        this.bookingNumber = bookingNumber;
    }

    public BigDecimal getBookingTotalAmount() {
        return bookingTotalAmount;
    }

    public void setBookingTotalAmount(BigDecimal bookingTotalAmount) {
        this.bookingTotalAmount = bookingTotalAmount;
    }

    public BigDecimal getTotalSuccessfulPayments() {
        return totalSuccessfulPayments;
    }

    public void setTotalSuccessfulPayments(BigDecimal totalSuccessfulPayments) {
        this.totalSuccessfulPayments = totalSuccessfulPayments;
    }

    public BigDecimal getRemainingBalance() {
        return remainingBalance;
    }

    public void setRemainingBalance(BigDecimal remainingBalance) {
        this.remainingBalance = remainingBalance;
    }

    public PaymentSummaryStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentSummaryStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }
}
