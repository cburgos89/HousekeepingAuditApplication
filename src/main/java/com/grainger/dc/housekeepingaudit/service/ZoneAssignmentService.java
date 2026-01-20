package com.grainger.dc.housekeepingaudit.service;

import com.grainger.dc.housekeepingaudit.dto.request.CreateZoneAssignmentRequest;
import com.grainger.dc.housekeepingaudit.dto.response.ZoneAssignmentResponse;
import com.grainger.dc.housekeepingaudit.entity.User;
import com.grainger.dc.housekeepingaudit.entity.Zone;
import com.grainger.dc.housekeepingaudit.entity.ZoneAssignment;
import com.grainger.dc.housekeepingaudit.repository.UserRepository;
import com.grainger.dc.housekeepingaudit.repository.ZoneAssignmentRepository;
import com.grainger.dc.housekeepingaudit.repository.ZoneRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ZoneAssignmentService {

    private final ZoneAssignmentRepository zoneAssignmentRepository;
    private final UserRepository userRepository;
    private final ZoneRepository zoneRepository;

    public ZoneAssignmentService(ZoneAssignmentRepository zoneAssignmentRepository,
                                 UserRepository userRepository,
                                 ZoneRepository zoneRepository) {
        this.zoneAssignmentRepository = zoneAssignmentRepository;
        this.userRepository = userRepository;
        this.zoneRepository = zoneRepository;
    }

    // ====== GET ALL ASSIGNMENTS ======
    public List<ZoneAssignmentResponse> getAllAssignments() {
        return zoneAssignmentRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ====== GET ASSIGNMENTS BY USER ======
    public List<ZoneAssignmentResponse> getAssignmentsByUser(Long userId) {
        return zoneAssignmentRepository.findByUserId(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ====== GET ASSIGNMENTS BY ZONE ======
    public List<ZoneAssignmentResponse> getAssignmentsByZone(Long zoneId) {
        return zoneAssignmentRepository.findByZoneId(zoneId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ====== GET USER'S PRIMARY ZONE ======
    public ZoneAssignmentResponse getUserPrimaryZone(Long userId) {
        ZoneAssignment assignment = zoneAssignmentRepository.findByUserIdAndIsPrimaryTrue(userId)
                .orElse(null);
        return assignment != null ? mapToResponse(assignment) : null;
    }

    // ====== CREATE ASSIGNMENT ======
    public ZoneAssignmentResponse createAssignment(CreateZoneAssignmentRequest request, Long assignedById) {
        // Check if assignment already exists
        if (zoneAssignmentRepository.existsByUserIdAndZoneId(request.getUserId(), request.getZoneId())) {
            throw new RuntimeException("User is already assigned to this zone");
        }

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found with id: " + request.getUserId()));

        Zone zone = zoneRepository.findById(request.getZoneId())
                .orElseThrow(() -> new RuntimeException("Zone not found with id: " + request.getZoneId()));

        User assignedBy = null;
        if (assignedById != null) {
            assignedBy = userRepository.findById(assignedById)
                    .orElseThrow(() -> new RuntimeException("Assigning user not found with id: " + assignedById));
        }

        // If this is set as primary, remove primary flag from other assignments
        if (request.isPrimary()) {
            removePrimaryFromUserAssignments(request.getUserId());
        }

        ZoneAssignment assignment = new ZoneAssignment();
        assignment.setUser(user);
        assignment.setZone(zone);
        assignment.setPrimary(request.isPrimary());
        assignment.setAssignedBy(assignedBy);

        ZoneAssignment savedAssignment = zoneAssignmentRepository.save(assignment);
        return mapToResponse(savedAssignment);
    }

    // ====== SET PRIMARY ZONE ======
    public ZoneAssignmentResponse setPrimaryZone(Long userId, Long zoneId) {
        ZoneAssignment assignment = zoneAssignmentRepository.findByUserIdAndZoneId(userId, zoneId)
                .orElseThrow(() -> new RuntimeException("Assignment not found for user: " + userId + " and zone: " + zoneId));

        // Remove primary flag from other assignments
        removePrimaryFromUserAssignments(userId);

        // Set this assignment as primary
        assignment.setPrimary(true);
        ZoneAssignment savedAssignment = zoneAssignmentRepository.save(assignment);
        return mapToResponse(savedAssignment);
    }

    // ====== REMOVE ASSIGNMENT ======
    public void removeAssignment(Long userId, Long zoneId) {
        ZoneAssignment assignment = zoneAssignmentRepository.findByUserIdAndZoneId(userId, zoneId)
                .orElseThrow(() -> new RuntimeException("Assignment not found for user: " + userId + " and zone: " + zoneId));
        zoneAssignmentRepository.delete(assignment);
    }

    // ====== DELETE ASSIGNMENT BY ID ======
    public void deleteAssignment(Long id) {
        ZoneAssignment assignment = zoneAssignmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Assignment not found with id: " + id));
        zoneAssignmentRepository.delete(assignment);
    }

    // ====== CHECK IF USER IS ASSIGNED TO ZONE ======
    public boolean isUserAssignedToZone(Long userId, Long zoneId) {
        return zoneAssignmentRepository.existsByUserIdAndZoneId(userId, zoneId);
    }

    // ====== HELPER: Remove primary flag from all user assignments ======
    private void removePrimaryFromUserAssignments(Long userId) {
        List<ZoneAssignment> assignments = zoneAssignmentRepository.findByUserId(userId);
        for (ZoneAssignment assignment : assignments) {
            if (assignment.isPrimary()) {
                assignment.setPrimary(false);
                zoneAssignmentRepository.save(assignment);
            }
        }
    }

    // ====== MAP TO RESPONSE ======
    private ZoneAssignmentResponse mapToResponse(ZoneAssignment assignment) {
        ZoneAssignmentResponse response = new ZoneAssignmentResponse();
        response.setId(assignment.getId());
        response.setUserId(assignment.getUser().getId());
        response.setUserUsername(assignment.getUser().getUsername());
        response.setUserFullName(assignment.getUser().getFirstName() + " " + assignment.getUser().getLastName());
        response.setZoneId(assignment.getZone().getId());
        response.setZoneName(assignment.getZone().getName());
        response.setPrimary(assignment.isPrimary());
        response.setAssignedAt(assignment.getAssignedAt());

        if (assignment.getAssignedBy() != null) {
            response.setAssignedById(assignment.getAssignedBy().getId());
            response.setAssignedByName(assignment.getAssignedBy().getFirstName() + " " + assignment.getAssignedBy().getLastName());
        }

        return response;
    }
}