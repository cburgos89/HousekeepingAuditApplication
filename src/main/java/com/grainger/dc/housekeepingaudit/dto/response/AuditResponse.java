package com.grainger.dc.housekeepingaudit.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AuditResponse {

    private Long id;
    private Long zoneId;
    private String zoneName;
    private Long auditorId;
    private String auditorName;
    private LocalDate auditDate;
    private Integer totalPoints;
    private Integer maxPoints;
    private BigDecimal scorePercentage;
    private Integer totalFailures;
    private String overallResult;
    private String notes;
    private LocalDateTime createdAt;
    private Long createdById;
    private String createdByName;
    private LocalDateTime updatedAt;
    private Long updatedById;
    private String updatedByName;
    private boolean isEdited;
    private List<AuditResultResponse> results = new ArrayList<>();

    // ====== CONSTRUCTORS ======

    public AuditResponse() {
    }

    public AuditResponse(Long id, Long zoneId, String zoneName, Long auditorId,
                         String auditorName, LocalDate auditDate, Integer totalPoints,
                         Integer maxPoints, BigDecimal scorePercentage,
                         Integer totalFailures, String overallResult, String notes,
                         LocalDateTime createdAt, Long createdById, String createdByName,
                         LocalDateTime updatedAt, Long updatedById, String updatedByName,
                         boolean isEdited, List<AuditResultResponse> results) {
        this.id = id;
        this.zoneId = zoneId;
        this.zoneName = zoneName;
        this.auditorId = auditorId;
        this.auditorName = auditorName;
        this.auditDate = auditDate;
        this.totalPoints = totalPoints;
        this.maxPoints = maxPoints;
        this.scorePercentage = scorePercentage;
        this.totalFailures = totalFailures;
        this.overallResult = overallResult;
        this.notes = notes;
        this.createdAt = createdAt;
        this.createdById = createdById;
        this.createdByName = createdByName;
        this.updatedAt = updatedAt;
        this.updatedById = updatedById;
        this.updatedByName = updatedByName;
        this.isEdited = isEdited;
        this.results = results;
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

    public Long getAuditorId() {
        return auditorId;
    }

    public void setAuditorId(Long auditorId) {
        this.auditorId = auditorId;
    }

    public String getAuditorName() {
        return auditorName;
    }

    public void setAuditorName(String auditorName) {
        this.auditorName = auditorName;
    }

    public LocalDate getAuditDate() {
        return auditDate;
    }

    public void setAuditDate(LocalDate auditDate) {
        this.auditDate = auditDate;
    }

    public Integer getTotalPoints() {
        return totalPoints;
    }

    public void setTotalPoints(Integer totalPoints) {
        this.totalPoints = totalPoints;
    }

    public Integer getMaxPoints() {
        return maxPoints;
    }

    public void setMaxPoints(Integer maxPoints) {
        this.maxPoints = maxPoints;
    }

    public BigDecimal getScorePercentage() {
        return scorePercentage;
    }

    public void setScorePercentage(BigDecimal scorePercentage) {
        this.scorePercentage = scorePercentage;
    }

    public Integer getTotalFailures() {
        return totalFailures;
    }

    public void setTotalFailures(Integer totalFailures) {
        this.totalFailures = totalFailures;
    }

    public String getOverallResult() {
        return overallResult;
    }

    public void setOverallResult(String overallResult) {
        this.overallResult = overallResult;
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

    public Long getCreatedById() {
        return createdById;
    }

    public void setCreatedById(Long createdById) {
        this.createdById = createdById;
    }

    public String getCreatedByName() {
        return createdByName;
    }

    public void setCreatedByName(String createdByName) {
        this.createdByName = createdByName;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Long getUpdatedById() {
        return updatedById;
    }

    public void setUpdatedById(Long updatedById) {
        this.updatedById = updatedById;
    }

    public String getUpdatedByName() {
        return updatedByName;
    }

    public void setUpdatedByName(String updatedByName) {
        this.updatedByName = updatedByName;
    }

    public boolean isEdited() {
        return isEdited;
    }

    public void setEdited(boolean edited) {
        isEdited = edited;
    }

    public List<AuditResultResponse> getResults() {
        return results;
    }

    public void setResults(List<AuditResultResponse> results) {
        this.results = results;
    }
}