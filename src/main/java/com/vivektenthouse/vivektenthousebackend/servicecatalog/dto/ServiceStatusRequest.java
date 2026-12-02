package com.vivektenthouse.vivektenthousebackend.servicecatalog.dto;

import jakarta.validation.constraints.NotNull;

public class ServiceStatusRequest {

    @NotNull
    private Boolean active;

    public ServiceStatusRequest() {
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
