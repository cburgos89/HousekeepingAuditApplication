package com.grainger.dc.housekeepingaudit.dto.response;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AuditPointResponse {

    private Long id;
    private Long zoneId;
    private String zoneName;
    private String name;
    private Integer sortOrder;
    private boolean isActive;
    private LocalDateTime createdAt;
    private List<ExpectationResponse> expectations = new ArrayList<>();

    // ====== CONSTRUCTORS ======

    public AuditPointResponse() {
    }

    public AuditPointResponse(Long id, Long zoneId, String zoneName, String name,
                              Integer sortOrder, boolean isActive,
                              LocalDateTime createdAt,
                              List<ExpectationResponse> expectations) {
        this.id = id;
        this.zoneId = zoneId;
        this.zoneName = zoneName;
        this.name = name;
        this.sortOrder = sortOrder;
        this.isActive = isActive;
        this.createdAt = createdAt;
        this.expectations = expectations;
    }

    // ====== GETTERS AND SETTERS ======

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getZoneId() {
        return zoneId;
    }

    public void setZoneId(Long zoneId) {
        this.zoneId = zoneId;
    }

    public String getZoneName() {
        return zoneName;
    }

    public void setZoneName(String zoneName) {
        this.zoneName = zoneName;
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

    public List<ExpectationResponse> getExpectations() {
        return expectations;
    }

    public void setExpectations(List<ExpectationResponse> expectations) {
        this.expectations = expectations;
    }
}