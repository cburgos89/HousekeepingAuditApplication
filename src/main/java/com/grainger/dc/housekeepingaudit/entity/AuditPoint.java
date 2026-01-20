package com.grainger.dc.housekeepingaudit.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "audit_points")
public class AuditPoint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "audit_point_id")
    private Long id;

    // Many audit points belong to one zone
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "zone_id", nullable = false)
    private Zone zone;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // ====== RELATIONSHIPS ======

    // Audit point contains many expectations
    @OneToMany(mappedBy = "auditPoint", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Expectation> expectations = new ArrayList<>();

    // ====== CONSTRUCTORS ======

    public AuditPoint() {
    }

    public AuditPoint(Long id, Zone zone, String name, Integer sortOrder,
                      boolean isActive, LocalDateTime createdAt) {
        this.id = id;
        this.zone = zone;
        this.name = name;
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

    public Zone getZone() {
        return zone;
    }

    public void setZone(Zone zone) {
        this.zone = zone;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    public List<Expectation> getExpectations() {
        return expectations;
    }

    public void setExpectations(List<Expectation> expectations) {
        this.expectations = expectations;
    }
}