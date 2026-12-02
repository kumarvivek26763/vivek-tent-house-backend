package com.vivektenthouse.vivektenthousebackend.staff.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;

public class StaffSummaryResponse {

    private long totalStaff;
    private long activeStaff;
    private long inactiveStaff;
    private long terminatedStaff;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private BigDecimal totalSalary;

    public StaffSummaryResponse() {
    }

    public StaffSummaryResponse(long totalStaff, long activeStaff, long inactiveStaff, long terminatedStaff,
                                BigDecimal totalSalary) {
        this.totalStaff = totalStaff;
        this.activeStaff = activeStaff;
        this.inactiveStaff = inactiveStaff;
        this.terminatedStaff = terminatedStaff;
        this.totalSalary = totalSalary;
    }

    public long getTotalStaff() {
        return totalStaff;
    }

    public void setTotalStaff(long totalStaff) {
        this.totalStaff = totalStaff;
    }

    public long getActiveStaff() {
        return activeStaff;
    }

    public void setActiveStaff(long activeStaff) {
        this.activeStaff = activeStaff;
    }

    public long getInactiveStaff() {
        return inactiveStaff;
    }

    public void setInactiveStaff(long inactiveStaff) {
        this.inactiveStaff = inactiveStaff;
    }

    public long getTerminatedStaff() {
        return terminatedStaff;
    }

    public void setTerminatedStaff(long terminatedStaff) {
        this.terminatedStaff = terminatedStaff;
    }

    public BigDecimal getTotalSalary() {
        return totalSalary;
    }

    public void setTotalSalary(BigDecimal totalSalary) {
        this.totalSalary = totalSalary;
    }
}
