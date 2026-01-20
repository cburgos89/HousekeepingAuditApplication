package com.grainger.dc.housekeepingaudit.dto.request;

import jakarta.validation.constraints.NotNull;

public class CreateZoneAssignmentRequest {

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull(message = "Zone ID is required")
    private Long zoneId;

    private boolean isPrimary = false;

    // ====== CONSTRUCTORS ======

    public CreateZoneAssignmentRequest() {
    }

    public CreateZoneAssignmentRequest(Long userId, Long zoneId, boolean isPrimary) {
        this.userId = userId;
        this.zoneId = zoneId;
        this.isPrimary = isPrimary;
    }

    // ====== GETTERS AND SETTERS ======

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getZoneId() {
        return zoneId;
    }

    public void setZoneId(Long zoneId) {
        this.zoneId = zoneId;
    }

    public boolean isPrimary() {
        return isPrimary;
    }

    public void setPrimary(boolean primary) {
        isPrimary = primary;
    }
}