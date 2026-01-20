package com.grainger.dc.housekeepingaudit.entity;

import jakarta.persistence.*;
import org.springframework.security.core.parameters.P;

import java.time.LocalDateTime;

@Entity
@Table(name = "zone_assignments",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "zone_id"}))
public class ZoneAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "zone_assignment_id")
    private Long id;

    // Many assignments belong to one user
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Many assignments belong to one zone
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "zone_id", nullable = false)
    private Zone zone;

    @Column(name = "is_primary", nullable = false)
    private boolean isPrimary = false;

    @Column(name = "assigned_at", updatable = false)
    private LocalDateTime assignedAt;

    // Many assignments can be made by one user (admin/manager)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_by")
    private User assignedBy;

    // ====== CONSTRUCTORS ======

    public ZoneAssignment() {}

    public ZoneAssignment(Long id, User user, Zone zone, boolean isPrimary, LocalDateTime assignedAt, User assignedBy) {
        this.id = id;
        this.user = user;
        this.zone = zone;
        this.isPrimary = isPrimary;
        this.assignedAt = assignedAt;
        this.assignedBy = assignedBy;
    }

    // ====== LIFECYCLE CALLBACKS ======

    @PrePersist
    protected void onCreate() {
        assignedAt = LocalDateTime.now();
    }

    // ====== GETTERS AND SETTERS ======

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Zone getZone() {
        return zone;
    }

    public void setZone(Zone zone) {
        this.zone = zone;
    }

    public boolean isPrimary() {
        return isPrimary;
    }

    public void setPrimary(boolean primary) {
        isPrimary = primary;
    }

    public LocalDateTime getAssignedAt() {
        return assignedAt;
    }

    public void setAssignedAt(LocalDateTime assignedAt) {
        this.assignedAt = assignedAt;
    }

    public User getAssignedBy() {
        return assignedBy;
    }

    public void setAssignedBy(User assignedBy) {
        this.assignedBy = assignedBy;
    }
}
