package com.grainger.dc.housekeepingaudit.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class AuditResultRequest {

    @NotNull(message = "Expectation ID is required")
    private Long expectationId;

    @NotNull(message = "Rating is required")
    @Pattern(regexp = "^[GR]$", message = "Rating must be 'G' or 'R'")
    private String rating;

    @Size(max = 500, message = "Notes cannot exceed 500 characters")
    private String notes;

    // ====== CONSTRUCTORS ======

    public AuditResultRequest() {
    }

    public AuditResultRequest(Long expectationId, String rating, String notes) {
        this.expectationId = expectationId;
        this.rating = rating;
        this.notes = notes;
    }

    // ====== GETTERS AND SETTERS ======

    public Long getExpectationId() {
        return expectationId;
    }

    public void setExpectationId(Long expectationId) {
        this.expectationId = expectationId;
    }

    public String getRating() {
        return rating;
    }

    public void setRating(String rating) {
        this.rating = rating;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}