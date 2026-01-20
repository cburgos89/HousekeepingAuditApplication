package com.grainger.dc.housekeepingaudit.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "zones")
public class Zone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "zone_id")
    private Long id;

    @Column(name = "name", nullable = false, unique = true, length = 10)
    private String name;

    @Column(name = "description", length = 255)
    private String description;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // ====== RELATIONSHIPS ======

    @OneToMany(mappedBy = "defaultZone")
    private List<User> usersWithDefault = new ArrayList<>();

    @OneToMany(mappedBy = "zone", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ZoneAssignment> zoneAssignments = new ArrayList<>();

    @OneToMany(mappedBy = "zone", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AuditPoint> auditPoints = new ArrayList<>();

    @OneToMany(mappedBy = "zone")
    private List<Audit> audits = new ArrayList<>();

    // ====== CONSTRUCTORS ======

    public Zone() {}

    public Zone(Long id, String name, String description, boolean active, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.active = active;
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<User> getUsersWithDefault() {
        return usersWithDefault;
    }

    public void setUsersWithDefault(List<User> usersWithDefault) {
        this.usersWithDefault = usersWithDefault;
    }

    public List<ZoneAssignment> getZoneAssignments() {
        return zoneAssignments;
    }

    public void setZoneAssignments(List<ZoneAssignment> zoneAssignments) {
        this.zoneAssignments = zoneAssignments;
    }

    public List<AuditPoint> getAuditPoints() {
        return auditPoints;
    }

    public void setAuditPoints(List<AuditPoint> auditPoints) {
        this.auditPoints = auditPoints;
    }

    public List<Audit> getAudits() {
        return audits;
    }

    public void setAudits(List<Audit> audits) {
        this.audits = audits;
    }
}