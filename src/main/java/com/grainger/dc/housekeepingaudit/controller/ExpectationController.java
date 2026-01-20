package com.grainger.dc.housekeepingaudit.controller;

import com.grainger.dc.housekeepingaudit.dto.request.CreateExpectationRequest;
import com.grainger.dc.housekeepingaudit.dto.response.ExpectationResponse;
import com.grainger.dc.housekeepingaudit.service.ExpectationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/expectations")
public class ExpectationController {

    private final ExpectationService expectationService;

    public ExpectationController(ExpectationService expectationService) {
        this.expectationService = expectationService;
    }

    // ====== GET ALL EXPECTATIONS ======
    @GetMapping
    public ResponseEntity<List<ExpectationResponse>> getAllExpectations() {
        List<ExpectationResponse> expectations = expectationService.getAllExpectations();
        return ResponseEntity.ok(expectations);
    }

    // ====== GET EXPECTATIONS BY AUDIT POINT ======
    @GetMapping("/audit-point/{auditPointId}")
    public ResponseEntity<List<ExpectationResponse>> getExpectationsByAuditPoint(
            @PathVariable Long auditPointId) {
        List<ExpectationResponse> expectations = expectationService.getExpectationsByAuditPoint(auditPointId);
        return ResponseEntity.ok(expectations);
    }

    // ====== GET ACTIVE EXPECTATIONS BY AUDIT POINT ======
    @GetMapping("/audit-point/{auditPointId}/active")
    public ResponseEntity<List<ExpectationResponse>> getActiveExpectationsByAuditPoint(
            @PathVariable Long auditPointId) {
        List<ExpectationResponse> expectations = expectationService.getActiveExpectationsByAuditPoint(auditPointId);
        return ResponseEntity.ok(expectations);
    }

    // ====== GET ACTIVE EXPECTATIONS BY ZONE ======
    @GetMapping("/zone/{zoneId}")
    public ResponseEntity<List<ExpectationResponse>> getActiveExpectationsByZone(
            @PathVariable Long zoneId) {
        List<ExpectationResponse> expectations = expectationService.getActiveExpectationsByZone(zoneId);
        return ResponseEntity.ok(expectations);
    }

    // ====== GET EXPECTATION BY ID ======
    @GetMapping("/{id}")
    public ResponseEntity<ExpectationResponse> getExpectationById(@PathVariable Long id) {
        ExpectationResponse expectation = expectationService.getExpectationById(id);
        return ResponseEntity.ok(expectation);
    }

    // ====== CREATE EXPECTATION ======
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ExpectationResponse> createExpectation(
            @Valid @RequestBody CreateExpectationRequest request) {
        ExpectationResponse expectation = expectationService.createExpectation(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(expectation);
    }

    // ====== UPDATE EXPECTATION ======
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ExpectationResponse> updateExpectation(@PathVariable Long id,
                                                                 @Valid @RequestBody CreateExpectationRequest request) {
        ExpectationResponse expectation = expectationService.updateExpectation(id, request);
        return ResponseEntity.ok(expectation);
    }

    // ====== DEACTIVATE EXPECTATION ======
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deactivateExpectation(@PathVariable Long id) {
        expectationService.deactivateExpectation(id);
        return ResponseEntity.noContent().build();
    }

    // ====== ACTIVATE EXPECTATION ======
    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> activateExpectation(@PathVariable Long id) {
        expectationService.activateExpectation(id);
        return ResponseEntity.noContent().build();
    }

    // ====== COUNT ACTIVE EXPECTATIONS BY ZONE ======
    @GetMapping("/zone/{zoneId}/count")
    public ResponseEntity<Integer> countActiveExpectationsByZone(@PathVariable Long zoneId) {
        int count = expectationService.countActiveExpectationsByZone(zoneId);
        return ResponseEntity.ok(count);
    }
}