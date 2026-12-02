package com.vivektenthouse.vivektenthousebackend.booking.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BookingRequest {

    @NotNull
    private Long customerId;

    @NotBlank
    @Size(max = 100)
    private String eventType;

    @NotNull
    private LocalDate eventDate;

    @NotBlank
    @Size(max = 255)
    private String eventLocation;

    @Size(max = 5000)
    private String notes;

    @NotEmpty(message = "At least one service must be booked")
    private List<@Valid BookingServiceRequest> services = new ArrayList<>();

    public BookingRequest() {
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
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
