package com.vivektenthouse.vivektenthousebackend.expense.dto;

import com.vivektenthouse.vivektenthousebackend.expense.enums.ExpenseStatus;
import jakarta.validation.constraints.NotNull;

public class ExpenseStatusUpdateRequest {

    @NotNull(message = "status is required")
    private ExpenseStatus status;

    public ExpenseStatusUpdateRequest() {
    }

    public ExpenseStatus getStatus() {
        return status;
    }

    public void setStatus(ExpenseStatus status) {
        this.status = status;
    }
}
