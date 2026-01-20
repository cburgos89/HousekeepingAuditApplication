package com.grainger.dc.housekeepingaudit.dto.response;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ZoneDetailResponse {

    private Long id;
    private String name;
    private String description;
    private boolean isActive;
    private LocalDateTime createdAt;
    private List<AuditPointResponse> auditPoints = new ArrayList<>();

    // ====== CONSTRUCTORS ======

    public ZoneDetailResponse() {
    }

    public ZoneDetailResponse(Long id, String name, String description,
                              boolean isActive, LocalDateTime createdAt,
                              List<AuditPointResponse> auditPoints) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.isActive = isActive;
        this.createdAt = createdAt;
        this.auditPoints = auditPoints;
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

    public List<AuditPointResponse> getAuditPoints() {
        return auditPoints;
    }

    public void setAuditPoints(List<AuditPointResponse> auditPoints) {
        this.auditPoints = auditPoints;
    }
}