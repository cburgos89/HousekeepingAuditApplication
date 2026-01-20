package com.grainger.dc.housekeepingaudit.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "expectations")
public class Expectation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "expectation_id")
    private Long id;

    // Many expectations belong to one audit point
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "audit_point_id", nullable = false)
    private AuditPoint auditPoint;

    @Column(name = "description", nullable = false, length = 500)
    private String description;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // ====== RELATIONSHIPS ======

    // Expectation can be rated in many audit results
    @OneToMany(mappedBy = "expectation")
    private List<AuditResult> auditResults = new ArrayList<>();

    // ====== CONSTRUCTORS ======

    public Expectation() {
    }

    public Expectation(Long id, AuditPoint auditPoint, String description,
                       Integer sortOrder, boolean isActive, LocalDateTime createdAt) {
        this.id = id;
        this.auditPoint = auditPoint;
        this.description = description;
        this.sortOrder = sortOrder;
        this.isActive = isActive;
        this.createdAt = createdAt;
    }

    // ====== LIFECYCLE CALLBACKS ======

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // ====== GETTERS AND SETTERS ======

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public AuditPoint getAuditPoint() {
        return auditPoint;
    }

    public void setAuditPoint(AuditPoint auditPoint) {
        this.auditPoint = auditPoint;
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

    public List<AuditResult> getAuditResults() {
        return auditResults;
    }

    public void setAuditResults(List<AuditResult> auditResults) {
        this.auditResults = auditResults;
    }
}