package com.grainger.dc.housekeepingaudit.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ZoneStatusResponse {

    private Long zoneId;
    private String zoneName;
    private boolean isAudited;
    private Long auditId;
    private LocalDate auditDate;
    private String auditorName;
    private BigDecimal scorePercentage;
    private Integer totalFailures;
    private String overallResult;
    private boolean isEdited;

    // ====== CONSTRUCTORS ======

    public ZoneStatusResponse() {
    }

    public ZoneStatusResponse(Long zoneId, String zoneName, boolean isAudited,
                              Long auditId, LocalDate auditDate, String auditorName,
                              BigDecimal scorePercentage, Integer totalFailures,
                              String overallResult, boolean isEdited) {
        this.zoneId = zoneId;
        this.zoneName = zoneName;
        this.isAudited = isAudited;
        this.auditId = auditId;
        this.auditDate = auditDate;
        this.auditorName = auditorName;
        this.scorePercentage = scorePercentage;
        this.totalFailures = totalFailures;
        this.overallResult = overallResult;
        this.isEdited = isEdited;
    }

    // ====== GETTERS AND SETTERS ======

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

    public boolean isAudited() {
        return isAudited;
    }

    public void setAudited(boolean audited) {
        isAudited = audited;
    }

    public Long getAuditId() {
        return auditId;
    }

    public void setAuditId(Long auditId) {
        this.auditId = auditId;
    }

    public LocalDate getAuditDate() {
        return auditDate;
    }

    public void setAuditDate(LocalDate auditDate) {
        this.auditDate = auditDate;
    }

    public String getAuditorName() {
        return auditorName;
    }

    public void setAuditorName(String auditorName) {
        this.auditorName = auditorName;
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