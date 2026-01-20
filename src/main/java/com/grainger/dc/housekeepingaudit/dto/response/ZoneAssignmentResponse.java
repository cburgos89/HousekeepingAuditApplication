package com.grainger.dc.housekeepingaudit.dto.response;

import java.time.LocalDateTime;

public class ZoneAssignmentResponse {

    private Long id;
    private Long userId;
    private String userUsername;
    private String userFullName;
    private Long zoneId;
    private String zoneName;
    private boolean isPrimary;
    private LocalDateTime assignedAt;
    private Long assignedById;
    private String assignedByName;

    // ====== CONSTRUCTORS ======

    public ZoneAssignmentResponse() {
    }

    public ZoneAssignmentResponse(Long id, Long userId, String userUsername,
                                  String userFullName, Long zoneId, String zoneName,
                                  boolean isPrimary, LocalDateTime assignedAt,
                                  Long assignedById, String assignedByName) {
        this.id = id;
        this.userId = userId;
        this.userUsername = userUsername;
        this.userFullName = userFullName;
        this.zoneId = zoneId;
        this.zoneName = zoneName;
        this.isPrimary = isPrimary;
        this.assignedAt = assignedAt;
        this.assignedById = assignedById;
        this.assignedByName = assignedByName;
    }

    // ====== GETTERS AND SETTERS ======

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUserUsername() {
        return userUsername;
    }

    public void setUserUsername(String userUsername) {
        this.userUsername = userUsername;
    }

    public String getUserFullName() {
        return userFullName;
    }

    public void setUserFullName(String userFullName) {
        this.userFullName = userFullName;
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

    public boolean isPrimary() {
        return isPrimary;
    }

    public void setPrimary(boolean primary) {
        isPrimary = primary;
    }

    public LocalDateTime getAssignedAt() {
        return assignedAt;
    }

    public void setAssignedAt(LocalDateTime assignedAt) {
        this.assignedAt = assignedAt;
    }

    public Long getAssignedById() {
        return assignedById;
    }

    public void setAssignedById(Long assignedById) {
        this.assignedById = assignedById;
    }

    public String getAssignedByName() {
        return assignedByName;
    }

    public void setAssignedByName(String assignedByName) {
        this.assignedByName = assignedByName;
    }
}