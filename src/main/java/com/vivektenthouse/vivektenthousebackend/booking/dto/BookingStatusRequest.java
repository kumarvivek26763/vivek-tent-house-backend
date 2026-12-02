package com.vivektenthouse.vivektenthousebackend.booking.dto;

import com.vivektenthouse.vivektenthousebackend.booking.entity.BookingStatus;
import jakarta.validation.constraints.NotNull;

public class BookingStatusRequest {

    @NotNull
    private BookingStatus status;

    public BookingStatusRequest() {
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }
}
