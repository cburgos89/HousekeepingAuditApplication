package com.grainger.dc.housekeepingaudit.dto.response;

import java.time.LocalDateTime;

public class AuditResultResponse {

    private Long id;
    private Long auditId;
    private Long expectationId;
    private String expectationDescription;
    private Long auditPointId;
    private String auditPointName;
    private String rating;
    private Integer points;
    private String notes;
    private LocalDateTime createdAt;

    // ====== CONSTRUCTORS ======

    public AuditResultResponse() {
    }

    public AuditResultResponse(Long id, Long auditId, Long expectationId,
                               String expectationDescription, Long auditPointId,
                               String auditPointName, String rating, Integer points,
                               String notes, LocalDateTime createdAt) {
        this.id = id;
        this.auditId = auditId;
        this.expectationId = expectationId;
        this.expectationDescription = expectationDescription;
        this.auditPointId = auditPointId;
        this.auditPointName = auditPointName;
        this.rating = rating;
        this.points = points;
        this.notes = notes;
        this.createdAt = createdAt;
    }

    // ====== GETTERS AND SETTERS ======

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAuditId() {
        return auditId;
    }

    public void setAuditId(Long auditId) {
        this.auditId = auditId;
    }

    public Long getExpectationId() {
        return expectationId;
    }

    public void setExpectationId(Long expectationId) {
        this.expectationId = expectationId;
    }

    public String getExpectationDescription() {
        return expectationDescription;
    }

    public void setExpectationDescription(String expectationDescription) {
        this.expectationDescription = expectationDescription;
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

    public String getRating() {
        return rating;
    }

    public void setRating(String rating) {
        this.rating = rating;
    }

    public Integer getPoints() {
        return points;
    }

    public void setPoints(Integer points) {
        this.points = points;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}