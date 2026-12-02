package com.vivektenthouse.vivektenthousebackend.staff.dto;

import com.vivektenthouse.vivektenthousebackend.staff.enums.EmploymentStatus;
import jakarta.validation.constraints.NotNull;

public class StaffStatusUpdateRequest {

    @NotNull(message = "status is required")
    private EmploymentStatus status;

    public StaffStatusUpdateRequest() {
    }

    public EmploymentStatus getStatus() {
        return status;
    }

    public void setStatus(EmploymentStatus status) {
        this.status = status;
    }
}
