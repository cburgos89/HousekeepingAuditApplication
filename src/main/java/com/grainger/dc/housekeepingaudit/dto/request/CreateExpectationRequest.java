package com.grainger.dc.housekeepingaudit.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CreateExpectationRequest {

    @NotNull(message = "Audit Point ID is required")
    private Long auditPointId;

    @NotBlank(message = "Description is required")
    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;

    @NotNull(message = "Sort order is required")
    private Integer sortOrder;

    // ====== CONSTRUCTORS ======

    public CreateExpectationRequest() {
    }

    public CreateExpectationRequest(Long auditPointId, String description,
                                    Integer sortOrder) {
        this.auditPointId = auditPointId;
        this.description = description;
        this.sortOrder = sortOrder;
    }

    // ====== GETTERS AND SETTERS ======

    public Long getAuditPointId() {
        return auditPointId;
    }

    public void setAuditPointId(Long auditPointId) {
        this.auditPointId = auditPointId;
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
}