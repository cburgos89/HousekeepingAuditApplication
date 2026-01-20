package com.grainger.dc.housekeepingaudit.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.ArrayList;
import java.util.List;

public class UpdateAuditRequest {

    private String notes;

    @NotEmpty(message = "Audit results are required")
    @Valid
    private List<AuditResultRequest> results = new ArrayList<>();

    // ====== CONSTRUCTORS ======

    public UpdateAuditRequest() {
    }

    public UpdateAuditRequest(String notes, List<AuditResultRequest> results) {
        this.notes = notes;
        this.results = results;
    }

    // ====== GETTERS AND SETTERS ======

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