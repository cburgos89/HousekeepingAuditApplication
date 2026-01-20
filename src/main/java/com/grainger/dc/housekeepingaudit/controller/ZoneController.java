package com.grainger.dc.housekeepingaudit.controller;

import com.grainger.dc.housekeepingaudit.dto.request.CreateZoneRequest;
import com.grainger.dc.housekeepingaudit.dto.response.ZoneDetailResponse;
import com.grainger.dc.housekeepingaudit.dto.response.ZoneResponse;
import com.grainger.dc.housekeepingaudit.service.ZoneService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/zones")
public class ZoneController {

    private final ZoneService zoneService;

    public ZoneController(ZoneService zoneService) {
        this.zoneService = zoneService;
    }

    // ====== GET ALL ZONES ======
    @GetMapping
    public ResponseEntity<List<ZoneResponse>> getAllZones() {
        List<ZoneResponse> zones = zoneService.getAllZones();
        return ResponseEntity.ok(zones);
    }

    // ====== GET ACTIVE ZONES ======
    @GetMapping("/active")
    public ResponseEntity<List<ZoneResponse>> getActiveZones() {
        List<ZoneResponse> zones = zoneService.getActiveZones();
        return ResponseEntity.ok(zones);
    }

    // ====== GET ZONE BY ID ======
    @GetMapping("/{id}")
    public ResponseEntity<ZoneResponse> getZoneById(@PathVariable Long id) {
        ZoneResponse zone = zoneService.getZoneById(id);
        return ResponseEntity.ok(zone);
    }

    // ====== GET ZONE BY NAME ======
    @GetMapping("/name/{name}")
    public ResponseEntity<ZoneResponse> getZoneByName(@PathVariable String name) {
        ZoneResponse zone = zoneService.getZoneByName(name);
        return ResponseEntity.ok(zone);
    }

    // ====== GET ZONE DETAIL (with audit points and expectations) ======
    @GetMapping("/{id}/detail")
    public ResponseEntity<ZoneDetailResponse> getZoneDetail(@PathVariable Long id) {
        ZoneDetailResponse zone = zoneService.getZoneDetail(id);
        return ResponseEntity.ok(zone);
    }

    // ====== CREATE ZONE ======
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ZoneResponse> createZone(@Valid @RequestBody CreateZoneRequest request) {
        ZoneResponse zone = zoneService.createZone(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(zone);
    }

    // ====== UPDATE ZONE ======
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ZoneResponse> updateZone(@PathVariable Long id,
                                                   @Valid @RequestBody CreateZoneRequest request) {
        ZoneResponse zone = zoneService.updateZone(id, request);
        return ResponseEntity.ok(zone);
    }

    // ====== DEACTIVATE ZONE ======
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deactivateZone(@PathVariable Long id) {
        zoneService.deactivateZone(id);
        return ResponseEntity.noContent().build();
    }

    // ====== ACTIVATE ZONE ======
    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> activateZone(@PathVariable Long id) {
        zoneService.activateZone(id);
        return ResponseEntity.noContent().build();
    }
}