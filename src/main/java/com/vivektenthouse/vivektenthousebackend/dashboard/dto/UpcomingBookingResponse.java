package com.vivektenthouse.vivektenthousebackend.dashboard.dto;

import com.vivektenthouse.vivektenthousebackend.booking.entity.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public class UpcomingBookingResponse {

    private Long id;
    private String bookingNumber;
    private String customerName;
    private String eventType;
    private LocalDate eventDate;
    private String eventLocation;
    private BookingStatus status;
    private BigDecimal totalAmount;

    public UpcomingBookingResponse() {
    }

    public UpcomingBookingResponse(Long id, String bookingNumber, String customerName,
                                   String eventType, LocalDate eventDate, String eventLocation,
                                   BookingStatus status, BigDecimal totalAmount) {
        this.id = id;
        this.bookingNumber = bookingNumber;
        this.customerName = customerName;
        this.eventType = eventType;
        this.eventDate = eventDate;
        this.eventLocation = eventLocation;
        this.status = status;
        this.totalAmount = totalAmount;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBookingNumber() {
        return bookingNumber;
    }

    public void setBookingNumber(String bookingNumber) {
        this.bookingNumber = bookingNumber;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public LocalDate getEventDate() {
        return eventDate;
    }

    public void setEventDate(LocalDate eventDate) {
        this.eventDate = eventDate;
    }

    public String getEventLocation() {
        return eventLocation;
    }

    public void setEventLocation(String eventLocation) {
        this.eventLocation = eventLocation;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
}
