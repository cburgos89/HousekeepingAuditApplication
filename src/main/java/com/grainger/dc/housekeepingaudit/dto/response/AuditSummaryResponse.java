package com.grainger.dc.housekeepingaudit.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public class AuditSummaryResponse {

    private Long id;
    private Long zoneId;
    private String zoneName;
    private String auditorName;
    private LocalDate auditDate;
    private BigDecimal scorePercentage;
    private Integer totalFailures;
    private String overallResult;
    private boolean isEdited;

    // ====== CONSTRUCTORS ======

    public AuditSummaryResponse() {
    }

    public AuditSummaryResponse(Long id, Long zoneId, String zoneName,
                                String auditorName, LocalDate auditDate,
                                BigDecimal scorePercentage, Integer totalFailures,
                                String overallResult, boolean isEdited) {
        this.id = id;
        this.zoneId = zoneId;
        this.zoneName = zoneName;
        this.auditorName = auditorName;
        this.auditDate = auditDate;
        this.scorePercentage = scorePercentage;
        this.totalFailures = totalFailures;
        this.overallResult = overallResult;
        this.isEdited = isEdited;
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

    public boolean isEdited() {
        return isEdited;
    }

    public void setEdited(boolean edited) {
        isEdited = edited;
    }
}