package com.grainger.dc.housekeepingaudit.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CreateAuditPointRequest {

    @NotNull(message = "Zone ID is required")
    private Long zoneId;

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name cannot exceed 100 characters")
    private String name;

    @NotNull(message = "Sort order is required")
    private Integer sortOrder;

    // ====== CONSTRUCTORS ======

    public CreateAuditPointRequest() {
    }

    public CreateAuditPointRequest(Long zoneId, String name, Integer sortOrder) {
        this.zoneId = zoneId;
        this.name = name;
        this.sortOrder = sortOrder;
    }

    // ====== GETTERS AND SETTERS ======

    public Long getZoneId() {
        return zoneId;
    }

    public void setZoneId(Long zoneId) {
        this.zoneId = zoneId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }
}