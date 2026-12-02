package com.vivektenthouse.vivektenthousebackend.booking.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

public class BookingFromEnquiryRequest {

    @Size(max = 5000)
    private String notes;

    @Valid
    private List<BookingServiceRequest> services = new ArrayList<>();

    public BookingFromEnquiryRequest() {
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public List<BookingServiceRequest> getServices() {
        return services;
    }

    public void setServices(List<BookingServiceRequest> services) {
        this.services = services;
    }
}
