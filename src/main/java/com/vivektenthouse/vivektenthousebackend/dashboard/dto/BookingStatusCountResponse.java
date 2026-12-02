package com.vivektenthouse.vivektenthousebackend.dashboard.dto;

import com.vivektenthouse.vivektenthousebackend.booking.entity.BookingStatus;

public class BookingStatusCountResponse {

    private BookingStatus status;
    private long count;

    public BookingStatusCountResponse() {
    }

    public BookingStatusCountResponse(BookingStatus status, long count) {
        this.status = status;
        this.count = count;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public long getCount() {
        return count;
    }

    public void setCount(long count) {
        this.count = count;
    }
}
