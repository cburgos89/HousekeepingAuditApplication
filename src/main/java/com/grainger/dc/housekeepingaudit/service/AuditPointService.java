package com.grainger.dc.housekeepingaudit.service;

import com.grainger.dc.housekeepingaudit.dto.request.CreateAuditPointRequest;
import com.grainger.dc.housekeepingaudit.dto.response.AuditPointResponse;
import com.grainger.dc.housekeepingaudit.dto.response.ExpectationResponse;
import com.grainger.dc.housekeepingaudit.entity.AuditPoint;
import com.grainger.dc.housekeepingaudit.entity.Expectation;
import com.grainger.dc.housekeepingaudit.entity.Zone;
import com.grainger.dc.housekeepingaudit.repository.AuditPointRepository;
import com.grainger.dc.housekeepingaudit.repository.ZoneRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class AuditPointService {

    private final AuditPointRepository auditPointRepository;
    private final ZoneRepository zoneRepository;

    public AuditPointService(AuditPointRepository auditPointRepository,
                             ZoneRepository zoneRepository) {
        this.auditPointRepository = auditPointRepository;
        this.zoneRepository = zoneRepository;
    }

    // ====== GET ALL AUDIT POINTS ======
    public List<AuditPointResponse> getAllAuditPoints() {
        return auditPointRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ====== GET AUDIT POINTS BY ZONE ======
    public List<AuditPointResponse> getAuditPointsByZone(Long zoneId) {
        return auditPointRepository.findByZoneIdOrderBySortOrder(zoneId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ====== GET ACTIVE AUDIT POINTS BY ZONE ======
    public List<AuditPointResponse> getActiveAuditPointsByZone(Long zoneId) {
        return auditPointRepository.findByZoneIdAndIsActiveTrueOrderBySortOrder(zoneId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ====== GET AUDIT POINT BY ID ======
    public AuditPointResponse getAuditPointById(Long id) {
        AuditPoint auditPoint = auditPointRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Audit Point not found with id: " + id));
        return mapToResponse(auditPoint);
    }

    // ====== CREATE AUDIT POINT ======
    public AuditPointResponse createAuditPoint(CreateAuditPointRequest request) {
        Zone zone = zoneRepository.findById(request.getZoneId())
                .orElseThrow(() -> new RuntimeException("Zone not found with id: " + request.getZoneId()));

        AuditPoint auditPoint = new AuditPoint();
        auditPoint.setZone(zone);
        auditPoint.setName(request.getName());
        auditPoint.setSortOrder(request.getSortOrder());
        auditPoint.setActive(true);

        AuditPoint savedAuditPoint = auditPointRepository.save(auditPoint);
        return mapToResponse(savedAuditPoint);
    }

    // ====== UPDATE AUDIT POINT ======
    public AuditPointResponse updateAuditPoint(Long id, CreateAuditPointRequest request) {
        AuditPoint auditPoint = auditPointRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Audit Point not found with id: " + id));

        // Update zone if changed
        if (!auditPoint.getZone().getId().equals(request.getZoneId())) {
            Zone zone = zoneRepository.findById(request.getZoneId())
                    .orElseThrow(() -> new RuntimeException("Zone not found with id: " + request.getZoneId()));
            auditPoint.setZone(zone);
        }

        auditPoint.setName(request.getName());
        auditPoint.setSortOrder(request.getSortOrder());

        AuditPoint savedAuditPoint = auditPointRepository.save(auditPoint);
        return mapToResponse(savedAuditPoint);
    }

    // ====== DEACTIVATE AUDIT POINT ======
    public void deactivateAuditPoint(Long id) {
        AuditPoint auditPoint = auditPointRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Audit Point not found with id: " + id));
        auditPoint.setActive(false);
        auditPointRepository.save(auditPoint);
    }

    // ====== ACTIVATE AUDIT POINT ======
    public void activateAuditPoint(Long id) {
        AuditPoint auditPoint = auditPointRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Audit Point not found with id: " + id));
        auditPoint.setActive(true);
        auditPointRepository.save(auditPoint);
    }

    // ====== GET AUDIT POINT ENTITY (for internal use) ======
    public AuditPoint getAuditPointEntityById(Long id) {
        return auditPointRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Audit Point not found with id: " + id));
    }

    // ====== MAP TO RESPONSE ======
    private AuditPointResponse mapToResponse(AuditPoint auditPoint) {
        AuditPointResponse response = new AuditPointResponse();
        response.setId(auditPoint.getId());
        response.setZoneId(auditPoint.getZone().getId());
        response.setZoneName(auditPoint.getZone().getName());
        response.setName(auditPoint.getName());
        response.setSortOrder(auditPoint.getSortOrder());
        response.setActive(auditPoint.isActive());
        response.setCreatedAt(auditPoint.getCreatedAt());

        // Map expectations
        if (auditPoint.getExpectations() != null) {
            List<ExpectationResponse> expectationResponses = auditPoint.getExpectations().stream()
                    .filter(Expectation::isActive)
                    .sorted((a, b) -> a.getSortOrder().compareTo(b.getSortOrder()))
                    .map(this::mapExpectationToResponse)
                    .collect(Collectors.toList());
            response.setExpectations(expectationResponses);
        }

        return response;
    }

    // ====== MAP EXPECTATION TO RESPONSE ======
    private ExpectationResponse mapExpectationToResponse(Expectation expectation) {
        ExpectationResponse response = new ExpectationResponse();
        response.setId(expectation.getId());
        response.setAuditPointId(expectation.getAuditPoint().getId());
        response.setAuditPointName(expectation.getAuditPoint().getName());
        response.setDescription(expectation.getDescription());
        response.setSortOrder(expectation.getSortOrder());
        response.setActive(expectation.isActive());
        response.setCreatedAt(expectation.getCreatedAt());
        return response;
    }
}