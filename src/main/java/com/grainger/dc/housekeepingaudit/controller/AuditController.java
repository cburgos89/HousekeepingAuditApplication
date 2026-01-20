package com.grainger.dc.housekeepingaudit.controller;

import com.grainger.dc.housekeepingaudit.dto.request.CreateAuditRequest;
import com.grainger.dc.housekeepingaudit.dto.request.UpdateAuditRequest;
import com.grainger.dc.housekeepingaudit.dto.response.AuditResponse;
import com.grainger.dc.housekeepingaudit.dto.response.AuditSummaryResponse;
import com.grainger.dc.housekeepingaudit.entity.User;
import com.grainger.dc.housekeepingaudit.enums.Role;
import com.grainger.dc.housekeepingaudit.service.AuditService;
import com.grainger.dc.housekeepingaudit.service.UserService;
import com.grainger.dc.housekeepingaudit.service.ZoneAssignmentService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/audits")
public class AuditController {

    private final AuditService auditService;
    private final UserService userService;
    private final ZoneAssignmentService zoneAssignmentService;

    public AuditController(AuditService auditService,
                           UserService userService,
                           ZoneAssignmentService zoneAssignmentService) {
        this.auditService = auditService;
        this.userService = userService;
        this.zoneAssignmentService = zoneAssignmentService;
    }

    // ====== GET ALL AUDITS ======
    @GetMapping
    public ResponseEntity<List<AuditSummaryResponse>> getAllAudits() {
        List<AuditSummaryResponse> audits = auditService.getAllAudits();
        return ResponseEntity.ok(audits);
    }

    // ====== GET AUDIT BY ID ======
    @GetMapping("/{id}")
    public ResponseEntity<AuditResponse> getAuditById(@PathVariable Long id) {
        AuditResponse audit = auditService.getAuditById(id);
        return ResponseEntity.ok(audit);
    }

    // ====== GET AUDITS BY ZONE ======
    @GetMapping("/zone/{zoneId}")
    public ResponseEntity<List<AuditSummaryResponse>> getAuditsByZone(@PathVariable Long zoneId) {
        List<AuditSummaryResponse> audits = auditService.getAuditsByZone(zoneId);
        return ResponseEntity.ok(audits);
    }

    // ====== GET AUDITS BY DATE ======
    @GetMapping("/date/{date}")
    public ResponseEntity<List<AuditSummaryResponse>> getAuditsByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<AuditSummaryResponse> audits = auditService.getAuditsByDate(date);
        return ResponseEntity.ok(audits);
    }

    // ====== GET TODAY'S AUDITS ======
    @GetMapping("/today")
    public ResponseEntity<List<AuditSummaryResponse>> getTodaysAudits() {
        List<AuditSummaryResponse> audits = auditService.getTodaysAudits();
        return ResponseEntity.ok(audits);
    }

    // ====== GET AUDITS BY AUDITOR ======
    @GetMapping("/auditor/{auditorId}")
    public ResponseEntity<List<AuditSummaryResponse>> getAuditsByAuditor(@PathVariable Long auditorId) {
        List<AuditSummaryResponse> audits = auditService.getAuditsByAuditor(auditorId);
        return ResponseEntity.ok(audits);
    }

    // ====== GET MY AUDITS ======
    @GetMapping("/my-audits")
    public ResponseEntity<List<AuditSummaryResponse>> getMyAudits() {
        Long auditorId = getCurrentUserId();
        List<AuditSummaryResponse> audits = auditService.getAuditsByAuditor(auditorId);
        return ResponseEntity.ok(audits);
    }

    // ====== GET AUDITS BY DATE RANGE ======
    @GetMapping("/range")
    public ResponseEntity<List<AuditSummaryResponse>> getAuditsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<AuditSummaryResponse> audits = auditService.getAuditsByDateRange(startDate, endDate);
        return ResponseEntity.ok(audits);
    }

    // ====== GET AUDIT BY ZONE AND DATE ======
    @GetMapping("/zone/{zoneId}/date/{date}")
    public ResponseEntity<AuditResponse> getAuditByZoneAndDate(
            @PathVariable Long zoneId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        AuditResponse audit = auditService.getAuditByZoneAndDate(zoneId, date);
        if (audit == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(audit);
    }

    // ====== CHECK IF AUDIT EXISTS ======
    @GetMapping("/exists/zone/{zoneId}/date/{date}")
    public ResponseEntity<Boolean> auditExists(
            @PathVariable Long zoneId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        boolean exists = auditService.auditExists(zoneId, date);
        return ResponseEntity.ok(exists);
    }

    // ====== CREATE AUDIT ======
    @PostMapping
    public ResponseEntity<AuditResponse> createAudit(@Valid @RequestBody CreateAuditRequest request) {
        User currentUser = getCurrentUser();

        // Supervisors can only audit assigned zones
        if (currentUser.getRole() == Role.SUPERVISOR) {
            boolean isAssigned = zoneAssignmentService.isUserAssignedToZone(
                    currentUser.getId(), request.getZoneId());
            if (!isAssigned) {
                throw new RuntimeException("You are not assigned to this zone");
            }
        }

        AuditResponse audit = auditService.createAudit(request, currentUser.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(audit);
    }

    // ====== UPDATE AUDIT ======
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<AuditResponse> updateAudit(@PathVariable Long id,
                                                     @Valid @RequestBody UpdateAuditRequest request) {
        Long updatedById = getCurrentUserId();
        AuditResponse audit = auditService.updateAudit(id, request, updatedById);
        return ResponseEntity.ok(audit);
    }

    // ====== DELETE AUDIT ======
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteAudit(@PathVariable Long id) {
        auditService.deleteAudit(id);
        return ResponseEntity.noContent().build();
    }

    // ====== HELPER: Get current user ID ======
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.getUserEntityByUsername(username);
        return user.getId();
    }

    // ====== HELPER: Get current user ======
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userService.getUserEntityByUsername(username);
    }
}