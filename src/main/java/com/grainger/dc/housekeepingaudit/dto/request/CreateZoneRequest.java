package com.grainger.dc.housekeepingaudit.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateZoneRequest {

    @NotBlank(message = "Zone name is required")
    @Size(max = 10, message = "Zone name cannot exceed 10 characters")
    private String name;

    @Size(max = 255, message = "Description cannot exceed 255 characters")
    private String description;

    // ====== CONSTRUCTORS ======

    public CreateZoneRequest() {
    }

    public CreateZoneRequest(String name, String description) {
        this.name = name;
        this.description = description;
    }

    // ====== GETTERS AND SETTERS ======

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}