package com.grainger.dc.housekeepingaudit.dto.response;

import java.time.LocalDateTime;

public class ExpectationResponse {

    private Long id;
    private Long auditPointId;
    private String auditPointName;
    private String description;
    private Integer sortOrder;
    private boolean isActive;
    private LocalDateTime createdAt;

    // ====== CONSTRUCTORS ======

    public ExpectationResponse() {
    }

    public ExpectationResponse(Long id, Long auditPointId, String auditPointName,
                               String description, Integer sortOrder,
                               boolean isActive, LocalDateTime createdAt) {
        this.id = id;
        this.auditPointId = auditPointId;
        this.auditPointName = auditPointName;
        this.description = description;
        this.sortOrder = sortOrder;
        this.isActive = isActive;
        this.createdAt = createdAt;
    }

    // ====== GETTERS AND SETTERS ======

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAuditPointId() {
        return auditPointId;
    }

    public void setAuditPointId(Long auditPointId) {
        this.auditPointId = auditPointId;
    }

    public String getAuditPointName() {
        return auditPointName;
    }

    public void setAuditPointName(String auditPointName) {
        this.auditPointName = auditPointName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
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
}