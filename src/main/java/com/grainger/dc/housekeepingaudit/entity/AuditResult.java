package com.grainger.dc.housekeepingaudit.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_results",
        uniqueConstraints = @UniqueConstraint(columnNames = {"audit_id", "expectation_id"}))
public class AuditResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "audit_result_id")
    private Long id;

    // Many results belong to one audit
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "audit_id", nullable = false)
    private Audit audit;

    // Many results rate one expectation
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "expectation_id", nullable = false)
    private Expectation expectation;

    @Column(name = "rating", nullable = false, length = 1)
    private String rating;

    @Column(name = "points", nullable = false)
    private Integer points;

    @Column(name = "notes", length = 500)
    private String notes;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // ====== CONSTRUCTORS ======

    public AuditResult() {
    }

    public AuditResult(Long id, Audit audit, Expectation expectation,
                       String rating, Integer points, String notes,
                       LocalDateTime createdAt) {
        this.id = id;
        this.audit = audit;
        this.expectation = expectation;
        this.rating = rating;
        this.points = points;
        this.notes = notes;
        this.createdAt = createdAt;
    }

    // ====== LIFECYCLE CALLBACKS ======

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        // Auto-calculate points based on rating
        if (rating != null) {
            points = rating.equals("G") ? 1 : 0;
        }
    }

    // ====== GETTERS AND SETTERS ======

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Audit getAudit() {
        return audit;
    }

    public void setAudit(Audit audit) {
        this.audit = audit;
    }

    public Expectation getExpectation() {
        return expectation;
    }

    public void setExpectation(Expectation expectation) {
        this.expectation = expectation;
    }

    public String getRating() {
        return rating;
    }

    public void setRating(String rating) {
        this.rating = rating;
        // Auto-calculate points when rating is set
        this.points = rating != null && rating.equals("G") ? 1 : 0;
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