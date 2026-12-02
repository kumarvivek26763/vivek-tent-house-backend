package com.vivektenthouse.vivektenthousebackend.dashboard.dto;

import java.time.LocalDateTime;

public class RecentActivityResponse {

    private String type;
    private String description;
    private Long referenceId;
    private String referenceNumber;
    private LocalDateTime occurredAt;

    public RecentActivityResponse() {
    }

    public RecentActivityResponse(String type, String description, Long referenceId,
                                  String referenceNumber, LocalDateTime occurredAt) {
        this.type = type;
        this.description = description;
        this.referenceId = referenceId;
        this.referenceNumber = referenceNumber;
        this.occurredAt = occurredAt;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getReferenceId() {
        return referenceId;
    }

    public void setReferenceId(Long referenceId) {
        this.referenceId = referenceId;
    }

    public String getReferenceNumber() {
        return referenceNumber;
    }

    public void setReferenceNumber(String referenceNumber) {
        this.referenceNumber = referenceNumber;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(LocalDateTime occurredAt) {
        this.occurredAt = occurredAt;
    }
}
