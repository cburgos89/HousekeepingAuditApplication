package com.grainger.dc.housekeepingaudit.entity;

import com.grainger.dc.housekeepingaudit.enums.Role;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long id;

    @Column(name = "username", nullable = false, unique = true, length = 7)
    private String username;

    @Column(name = "password", nullable = false, length = 255)
    private String password;

    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private Role role;

    // Many users can have the same default zone
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "default_zone_id", referencedColumnName = "zone_id")
    private Zone defaultZone;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ====== RELATIONSHIPS ======
    // User can be assigned to many zones
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ZoneAssignment> zoneAssignments = new ArrayList<>();

    // User can perform many audits
    @OneToMany(mappedBy = "auditor")
    private List<Audit> auditsPerformed = new ArrayList<>();

    // User can create many audits
    @OneToMany(mappedBy = "createdBy")
    private List<Audit> auditsCreated = new ArrayList<>();

    // User can edit many audits
    @OneToMany(mappedBy = "updatedBy")
    private List<Audit> auditsUpdated = new ArrayList<>();

    // User can assign other users to zone
    @OneToMany(mappedBy = "assignedBy")
    private List<ZoneAssignment> assignnmentsMade = new ArrayList<>();

    // ====== CONSTRUCTORS ======
    public User() {}

    public User(Long id, String username, String password, String firstName,
                String lastName, String email, Role role, Zone defaultZone,
                boolean isActive, LocalDateTime createdAt, LocalDateTime updatedAt,
                List<ZoneAssignment> zoneAssignments, List<Audit> auditsPerformed,
                List<Audit> auditsCreated, List<Audit> auditsUpdated,
                List<ZoneAssignment> assignnmentsMade) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.role = role;
        this.defaultZone = defaultZone;
        this.isActive = isActive;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.zoneAssignments = zoneAssignments;
        this.auditsPerformed = auditsPerformed;
        this.auditsCreated = auditsCreated;
        this.auditsUpdated = auditsUpdated;
        this.assignnmentsMade = assignnmentsMade;
    }

    // ====== LIFECYCLE CALLBACKS ======
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ====== GETTERS AND SETTERS ======
    public List<ZoneAssignment> getAssignnmentsMade() {
        return assignnmentsMade;
    }

    public void setAssignnmentsMade(List<ZoneAssignment> assignnmentsMade) {
        this.assignnmentsMade = assignnmentsMade;
    }

    public List<Audit> getAuditsUpdated() {
        return auditsUpdated;
    }

    public void setAuditsUpdated(List<Audit> auditsUpdated) {
        this.auditsUpdated = auditsUpdated;
    }

    public List<Audit> getAuditsCreated() {
        return auditsCreated;
    }

    public void setAuditsCreated(List<Audit> auditsCreated) {
        this.auditsCreated = auditsCreated;
    }

    public List<Audit> getAuditsPerformed() {
        return auditsPerformed;
    }

    public void setAuditsPerformed(List<Audit> auditsPerformed) {
        this.auditsPerformed = auditsPerformed;
    }

    public List<ZoneAssignment> getZoneAssignments() {
        return zoneAssignments;
    }

    public void setZoneAssignments(List<ZoneAssignment> zoneAssignments) {
        this.zoneAssignments = zoneAssignments;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public Zone getDefaultZone() {
        return defaultZone;
    }

    public void setDefaultZone(Zone defaultZone) {
        this.defaultZone = defaultZone;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
