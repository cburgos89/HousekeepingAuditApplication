package com.grainger.dc.housekeepingaudit.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CreateAuditRequest {

    @NotNull(message = "Zone ID is required")
    private Long zoneId;

    @NotNull(message = "Audit date is required")
    private LocalDate auditDate;

    private String notes;

    @NotEmpty(message = "Audit results are required")
    @Valid
    private List<AuditResultRequest> results = new ArrayList<>();

    // ====== CONSTRUCTORS ======

    public CreateAuditRequest() {
    }

    public CreateAuditRequest(Long zoneId, LocalDate auditDate, String notes,
                              List<AuditResultRequest> results) {
        this.zoneId = zoneId;
        this.auditDate = auditDate;
        this.notes = notes;
        this.results = results;
    }

    // ====== GETTERS AND SETTERS ======

    public Long getZoneId() {
        return zoneId;
    }

    public void setZoneId(Long zoneId) {
        this.zoneId = zoneId;
    }

    public LocalDate getAuditDate() {
        return auditDate;
    }

    public void setAuditDate(LocalDate auditDate) {
        this.auditDate = auditDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public List<AuditResultRequest> getResults() {
        return results;
    }

    public void setResults(List<AuditResultRequest> results) {
        this.results = results;
    }
}