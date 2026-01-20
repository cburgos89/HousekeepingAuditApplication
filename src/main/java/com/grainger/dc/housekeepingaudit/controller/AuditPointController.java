package com.grainger.dc.housekeepingaudit.controller;

import com.grainger.dc.housekeepingaudit.dto.request.CreateAuditPointRequest;
import com.grainger.dc.housekeepingaudit.dto.response.AuditPointResponse;
import com.grainger.dc.housekeepingaudit.service.AuditPointService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/audit-points")
public class AuditPointController {

    private final AuditPointService auditPointService;

    public AuditPointController(AuditPointService auditPointService) {
        this.auditPointService = auditPointService;
    }

    // ====== GET ALL AUDIT POINTS ======
    @GetMapping
    public ResponseEntity<List<AuditPointResponse>> getAllAuditPoints() {
        List<AuditPointResponse> auditPoints = auditPointService.getAllAuditPoints();
        return ResponseEntity.ok(auditPoints);
    }

    // ====== GET AUDIT POINTS BY ZONE ======
    @GetMapping("/zone/{zoneId}")
    public ResponseEntity<List<AuditPointResponse>> getAuditPointsByZone(@PathVariable Long zoneId) {
        List<AuditPointResponse> auditPoints = auditPointService.getAuditPointsByZone(zoneId);
        return ResponseEntity.ok(auditPoints);
    }

    // ====== GET ACTIVE AUDIT POINTS BY ZONE ======
    @GetMapping("/zone/{zoneId}/active")
    public ResponseEntity<List<AuditPointResponse>> getActiveAuditPointsByZone(@PathVariable Long zoneId) {
        List<AuditPointResponse> auditPoints = auditPointService.getActiveAuditPointsByZone(zoneId);
        return ResponseEntity.ok(auditPoints);
    }

    // ====== GET AUDIT POINT BY ID ======
    @GetMapping("/{id}")
    public ResponseEntity<AuditPointResponse> getAuditPointById(@PathVariable Long id) {
        AuditPointResponse auditPoint = auditPointService.getAuditPointById(id);
        return ResponseEntity.ok(auditPoint);
    }

    // ====== CREATE AUDIT POINT ======
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AuditPointResponse> createAuditPoint(
            @Valid @RequestBody CreateAuditPointRequest request) {
        AuditPointResponse auditPoint = auditPointService.createAuditPoint(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(auditPoint);
    }

    // ====== UPDATE AUDIT POINT ======
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AuditPointResponse> updateAuditPoint(@PathVariable Long id,
                                                               @Valid @RequestBody CreateAuditPointRequest request) {
        AuditPointResponse auditPoint = auditPointService.updateAuditPoint(id, request);
        return ResponseEntity.ok(auditPoint);
    }

    // ====== DEACTIVATE AUDIT POINT ======
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deactivateAuditPoint(@PathVariable Long id) {
        auditPointService.deactivateAuditPoint(id);
        return ResponseEntity.noContent().build();
    }

    // ====== ACTIVATE AUDIT POINT ======
    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> activateAuditPoint(@PathVariable Long id) {
        auditPointService.activateAuditPoint(id);
        return ResponseEntity.noContent().build();
    }
}