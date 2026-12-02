package com.vivektenthouse.vivektenthousebackend.enquiry.dto;

import com.vivektenthouse.vivektenthousebackend.enquiry.entity.EnquiryStatus;
import jakarta.validation.constraints.NotNull;

public class EnquiryStatusRequest {

    @NotNull
    private EnquiryStatus status;

    public EnquiryStatusRequest() {
    }

    public EnquiryStatus getStatus() {
        return status;
    }

    public void setStatus(EnquiryStatus status) {
        this.status = status;
    }
}
