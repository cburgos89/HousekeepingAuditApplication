package com.grainger.dc.housekeepingaudit.service;

import com.grainger.dc.housekeepingaudit.dto.request.CreateZoneRequest;
import com.grainger.dc.housekeepingaudit.dto.response.AuditPointResponse;
import com.grainger.dc.housekeepingaudit.dto.response.ExpectationResponse;
import com.grainger.dc.housekeepingaudit.dto.response.ZoneDetailResponse;
import com.grainger.dc.housekeepingaudit.dto.response.ZoneResponse;
import com.grainger.dc.housekeepingaudit.entity.AuditPoint;
import com.grainger.dc.housekeepingaudit.entity.Expectation;
import com.grainger.dc.housekeepingaudit.entity.Zone;
import com.grainger.dc.housekeepingaudit.repository.ZoneRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ZoneService {

    private final ZoneRepository zoneRepository;

    public ZoneService(ZoneRepository zoneRepository) {
        this.zoneRepository = zoneRepository;
    }

    // ====== GET ALL ZONES ======
    public List<ZoneResponse> getAllZones() {
        return zoneRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ====== GET ACTIVE ZONES ======
    public List<ZoneResponse> getActiveZones() {
        return zoneRepository.findByActiveTrue().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ====== GET ZONE BY ID ======
    public ZoneResponse getZoneById(Long id) {
        Zone zone = zoneRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Zone not found with id: " + id));
        return mapToResponse(zone);
    }

    // ====== GET ZONE BY NAME ======
    public ZoneResponse getZoneByName(String name) {
        Zone zone = zoneRepository.findByName(name)
                .orElseThrow(() -> new RuntimeException("Zone not found with name: " + name));
        return mapToResponse(zone);
    }

    // ====== GET ZONE DETAIL (with audit points and expectations) ======
    public ZoneDetailResponse getZoneDetail(Long id) {
        Zone zone = zoneRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Zone not found with id: " + id));
        return mapToDetailResponse(zone);
    }

    // ====== CREATE ZONE ======
    public ZoneResponse createZone(CreateZoneRequest request) {
        // Check if zone name already exists
        if (zoneRepository.existsByName(request.getName())) {
            throw new RuntimeException("Zone already exists with name: " + request.getName());
        }

        Zone zone = new Zone();
        zone.setName(request.getName());
        zone.setDescription(request.getDescription());
        zone.setActive(true);

        Zone savedZone = zoneRepository.save(zone);
        return mapToResponse(savedZone);
    }

    // ====== UPDATE ZONE ======
    public ZoneResponse updateZone(Long id, CreateZoneRequest request) {
        Zone zone = zoneRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Zone not found with id: " + id));

        // Check if new name is taken by another zone
        if (!zone.getName().equals(request.getName()) && zoneRepository.existsByName(request.getName())) {
            throw new RuntimeException("Zone already exists with name: " + request.getName());
        }

        zone.setName(request.getName());
        zone.setDescription(request.getDescription());

        Zone savedZone = zoneRepository.save(zone);
        return mapToResponse(savedZone);
    }

    // ====== DEACTIVATE ZONE ======
    public void deactivateZone(Long id) {
        Zone zone = zoneRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Zone not found with id: " + id));
        zone.setActive(false);
        zoneRepository.save(zone);
    }

    // ====== ACTIVATE ZONE ======
    public void activateZone(Long id) {
        Zone zone = zoneRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Zone not found with id: " + id));
        zone.setActive(true);
        zoneRepository.save(zone);
    }

    // ====== GET ZONE ENTITY (for internal use) ======
    public Zone getZoneEntityById(Long id) {
        return zoneRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Zone not found with id: " + id));
    }

    // ====== MAP TO RESPONSE ======
    private ZoneResponse mapToResponse(Zone zone) {
        ZoneResponse response = new ZoneResponse();
        response.setId(zone.getId());
        response.setName(zone.getName());
        response.setDescription(zone.getDescription());
        response.setActive(zone.isActive());
        response.setCreatedAt(zone.getCreatedAt());

        // Count audit points
        int auditPointCount = zone.getAuditPoints() != null ? zone.getAuditPoints().size() : 0;
        response.setAuditPointCount(auditPointCount);

        // Count expectations across all audit points
        int expectationCount = 0;
        if (zone.getAuditPoints() != null) {
            for (AuditPoint ap : zone.getAuditPoints()) {
                if (ap.getExpectations() != null) {
                    expectationCount += ap.getExpectations().size();
                }
            }
        }
        response.setExpectationCount(expectationCount);

        return response;
    }

    // ====== MAP TO DETAIL RESPONSE ======
    private ZoneDetailResponse mapToDetailResponse(Zone zone) {
        ZoneDetailResponse response = new ZoneDetailResponse();
        response.setId(zone.getId());
        response.setName(zone.getName());
        response.setDescription(zone.getDescription());
        response.setActive(zone.isActive());
        response.setCreatedAt(zone.getCreatedAt());

        // Map audit points with their expectations
        if (zone.getAuditPoints() != null) {
            List<AuditPointResponse> auditPointResponses = zone.getAuditPoints().stream()
                    .filter(AuditPoint::isActive)
                    .sorted((a, b) -> a.getSortOrder().compareTo(b.getSortOrder()))
                    .map(this::mapAuditPointToResponse)
                    .collect(Collectors.toList());
            response.setAuditPoints(auditPointResponses);
        }

        return response;
    }

    // ====== MAP AUDIT POINT TO RESPONSE ======
    private AuditPointResponse mapAuditPointToResponse(AuditPoint auditPoint) {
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