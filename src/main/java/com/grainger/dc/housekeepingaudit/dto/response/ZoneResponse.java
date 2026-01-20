package com.grainger.dc.housekeepingaudit.dto.response;

import java.time.LocalDateTime;

public class ZoneResponse {

    private Long id;
    private String name;
    private String description;
    private boolean isActive;
    private LocalDateTime createdAt;
    private int auditPointCount;
    private int expectationCount;

    // ====== CONSTRUCTORS ======

    public ZoneResponse() {
    }

    public ZoneResponse(Long id, String name, String description, boolean isActive,
                        LocalDateTime createdAt, int auditPointCount,
                        int expectationCount) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.isActive = isActive;
        this.createdAt = createdAt;
        this.auditPointCount = auditPointCount;
        this.expectationCount = expectationCount;
    }

    // ====== GETTERS AND SETTERS ======

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public int getAuditPointCount() {
        return auditPointCount;
    }

    public void setAuditPointCount(int auditPointCount) {
        this.auditPointCount = auditPointCount;
    }

    public int getExpectationCount() {
        return expectationCount;
    }

    public void setExpectationCount(int expectationCount) {
        this.expectationCount = expectationCount;
    }
}