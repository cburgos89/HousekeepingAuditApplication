package com.grainger.dc.housekeepingaudit.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "audits",
        uniqueConstraints = @UniqueConstraint(columnNames = {"zone_id", "audit_date"}))
public class Audit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "audit_id")
    private Long id;

    // Many audits belong to one zone
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "zone_id", nullable = false)
    private Zone zone;

    // Many audits performed by one user
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "auditor_id", nullable = false)
    private User auditor;

    @Column(name = "audit_date", nullable = false)
    private LocalDate auditDate;

    @Column(name = "total_points")
    private Integer totalPoints;

    @Column(name = "max_points")
    private Integer maxPoints;

    @Column(name = "score_percentage", precision = 5, scale = 2)
    private BigDecimal scorePercentage;

    @Column(name = "total_failures")
    private Integer totalFailures;

    @Column(name = "overall_result", length = 10)
    private String overallResult;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // Many audits created by one user
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Many audits can be edited by one user (nullable)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by")
    private User updatedBy;

    @Column(name = "is_edited", nullable = false)
    private boolean isEdited = false;

    // ====== RELATIONSHIPS ======

    // Audit contains many results
    @OneToMany(mappedBy = "audit", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AuditResult> auditResults = new ArrayList<>();

    // ====== CONSTRUCTORS ======

    public Audit() {
    }

    public Audit(Long id, Zone zone, User auditor, LocalDate auditDate,
                 Integer totalPoints, Integer maxPoints, BigDecimal scorePercentage,
                 Integer totalFailures, String overallResult, String notes,
                 LocalDateTime createdAt, User createdBy, LocalDateTime updatedAt,
                 User updatedBy, boolean isEdited) {
        this.id = id;
        this.zone = zone;
        this.auditor = auditor;
        this.auditDate = auditDate;
        this.totalPoints = totalPoints;
        this.maxPoints = maxPoints;
        this.scorePercentage = scorePercentage;
        this.totalFailures = totalFailures;
        this.overallResult = overallResult;
        this.notes = notes;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.updatedAt = updatedAt;
        this.updatedBy = updatedBy;
        this.isEdited = isEdited;
    }

    // ====== LIFECYCLE CALLBACKS ======

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ====== GETTERS AND SETTERS ======

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Zone getZone() {
        return zone;
    }

    public void setZone(Zone zone) {
        this.zone = zone;
    }

    public User getAuditor() {
        return auditor;
    }

    public void setAuditor(User auditor) {
        this.auditor = auditor;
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

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public User getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(User updatedBy) {
        this.updatedBy = updatedBy;
    }

    public boolean isEdited() {
        return isEdited;
    }

    public void setEdited(boolean edited) {
        isEdited = edited;
    }

    public List<AuditResult> getAuditResults() {
        return auditResults;
    }

    public void setAuditResults(List<AuditResult> auditResults) {
        this.auditResults = auditResults;
    }
}