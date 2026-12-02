package com.vivektenthouse.vivektenthousebackend.payment.dto;

import com.vivektenthouse.vivektenthousebackend.payment.enums.PaymentStatus;
import jakarta.validation.constraints.NotNull;

public class PaymentStatusRequest {

    @NotNull(message = "Payment status is required")
    private PaymentStatus status;

    public PaymentStatusRequest() {
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }
}
