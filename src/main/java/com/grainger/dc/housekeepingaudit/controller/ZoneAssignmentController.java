package com.grainger.dc.housekeepingaudit.controller;

import com.grainger.dc.housekeepingaudit.dto.request.CreateZoneAssignmentRequest;
import com.grainger.dc.housekeepingaudit.dto.response.ZoneAssignmentResponse;
import com.grainger.dc.housekeepingaudit.entity.User;
import com.grainger.dc.housekeepingaudit.service.UserService;
import com.grainger.dc.housekeepingaudit.service.ZoneAssignmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/zone-assignments")
public class ZoneAssignmentController {

    private final ZoneAssignmentService zoneAssignmentService;
    private final UserService userService;

    public ZoneAssignmentController(ZoneAssignmentService zoneAssignmentService,
                                    UserService userService) {
        this.zoneAssignmentService = zoneAssignmentService;
        this.userService = userService;
    }

    // ====== GET ALL ASSIGNMENTS ======
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<ZoneAssignmentResponse>> getAllAssignments() {
        List<ZoneAssignmentResponse> assignments = zoneAssignmentService.getAllAssignments();
        return ResponseEntity.ok(assignments);
    }

    // ====== GET ASSIGNMENTS BY USER ======
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER') or @userSecurity.isCurrentUser(#userId)")
    public ResponseEntity<List<ZoneAssignmentResponse>> getAssignmentsByUser(@PathVariable Long userId) {
        List<ZoneAssignmentResponse> assignments = zoneAssignmentService.getAssignmentsByUser(userId);
        return ResponseEntity.ok(assignments);
    }

    // ====== GET ASSIGNMENTS BY ZONE ======
    @GetMapping("/zone/{zoneId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<ZoneAssignmentResponse>> getAssignmentsByZone(@PathVariable Long zoneId) {
        List<ZoneAssignmentResponse> assignments = zoneAssignmentService.getAssignmentsByZone(zoneId);
        return ResponseEntity.ok(assignments);
    }

    // ====== GET USER'S PRIMARY ZONE ======
    @GetMapping("/user/{userId}/primary")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER') or @userSecurity.isCurrentUser(#userId)")
    public ResponseEntity<ZoneAssignmentResponse> getUserPrimaryZone(@PathVariable Long userId) {
        ZoneAssignmentResponse assignment = zoneAssignmentService.getUserPrimaryZone(userId);
        if (assignment == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(assignment);
    }

    // ====== CREATE ASSIGNMENT ======
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ZoneAssignmentResponse> createAssignment(
            @Valid @RequestBody CreateZoneAssignmentRequest request) {
        Long assignedById = getCurrentUserId();
        ZoneAssignmentResponse assignment = zoneAssignmentService.createAssignment(request, assignedById);
        return ResponseEntity.status(HttpStatus.CREATED).body(assignment);
    }

    // ====== SET PRIMARY ZONE ======
    @PatchMapping("/user/{userId}/zone/{zoneId}/primary")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ZoneAssignmentResponse> setPrimaryZone(@PathVariable Long userId,
                                                                 @PathVariable Long zoneId) {
        ZoneAssignmentResponse assignment = zoneAssignmentService.setPrimaryZone(userId, zoneId);
        return ResponseEntity.ok(assignment);
    }

    // ====== REMOVE ASSIGNMENT BY USER AND ZONE ======
    @DeleteMapping("/user/{userId}/zone/{zoneId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> removeAssignment(@PathVariable Long userId,
                                                 @PathVariable Long zoneId) {
        zoneAssignmentService.removeAssignment(userId, zoneId);
        return ResponseEntity.noContent().build();
    }

    // ====== DELETE ASSIGNMENT BY ID ======
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> deleteAssignment(@PathVariable Long id) {
        zoneAssignmentService.deleteAssignment(id);
        return ResponseEntity.noContent().build();
    }

    // ====== CHECK IF USER IS ASSIGNED TO ZONE ======
    @GetMapping("/check/user/{userId}/zone/{zoneId}")
    public ResponseEntity<Boolean> isUserAssignedToZone(@PathVariable Long userId,
                                                        @PathVariable Long zoneId) {
        boolean isAssigned = zoneAssignmentService.isUserAssignedToZone(userId, zoneId);
        return ResponseEntity.ok(isAssigned);
    }

    // ====== HELPER: Get current user ID ======
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.getUserEntityByUsername(username);
        return user.getId();
    }
}