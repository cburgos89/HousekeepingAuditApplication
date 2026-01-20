package com.grainger.dc.housekeepingaudit.service;

import com.grainger.dc.housekeepingaudit.dto.request.CreateExpectationRequest;
import com.grainger.dc.housekeepingaudit.dto.response.ExpectationResponse;
import com.grainger.dc.housekeepingaudit.entity.AuditPoint;
import com.grainger.dc.housekeepingaudit.entity.Expectation;
import com.grainger.dc.housekeepingaudit.repository.AuditPointRepository;
import com.grainger.dc.housekeepingaudit.repository.ExpectationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ExpectationService {

    private final ExpectationRepository expectationRepository;
    private final AuditPointRepository auditPointRepository;

    public ExpectationService(ExpectationRepository expectationRepository,
                              AuditPointRepository auditPointRepository) {
        this.expectationRepository = expectationRepository;
        this.auditPointRepository = auditPointRepository;
    }

    // ====== GET ALL EXPECTATIONS ======
    public List<ExpectationResponse> getAllExpectations() {
        return expectationRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ====== GET EXPECTATIONS BY AUDIT POINT ======
    public List<ExpectationResponse> getExpectationsByAuditPoint(Long auditPointId) {
        return expectationRepository.findByAuditPointIdOrderBySortOrder(auditPointId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ====== GET ACTIVE EXPECTATIONS BY AUDIT POINT ======
    public List<ExpectationResponse> getActiveExpectationsByAuditPoint(Long auditPointId) {
        return expectationRepository.findByAuditPointIdAndIsActiveTrueOrderBySortOrder(auditPointId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ====== GET ACTIVE EXPECTATIONS BY ZONE ======
    public List<ExpectationResponse> getActiveExpectationsByZone(Long zoneId) {
        return expectationRepository.findByAuditPointZoneIdAndIsActiveTrueOrderByAuditPointSortOrderAscSortOrderAsc(zoneId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ====== GET EXPECTATION BY ID ======
    public ExpectationResponse getExpectationById(Long id) {
        Expectation expectation = expectationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expectation not found with id: " + id));
        return mapToResponse(expectation);
    }

    // ====== CREATE EXPECTATION ======
    public ExpectationResponse createExpectation(CreateExpectationRequest request) {
        AuditPoint auditPoint = auditPointRepository.findById(request.getAuditPointId())
                .orElseThrow(() -> new RuntimeException("Audit Point not found with id: " + request.getAuditPointId()));

        Expectation expectation = new Expectation();
        expectation.setAuditPoint(auditPoint);
        expectation.setDescription(request.getDescription());
        expectation.setSortOrder(request.getSortOrder());
        expectation.setActive(true);

        Expectation savedExpectation = expectationRepository.save(expectation);
        return mapToResponse(savedExpectation);
    }

    // ====== UPDATE EXPECTATION ======
    public ExpectationResponse updateExpectation(Long id, CreateExpectationRequest request) {
        Expectation expectation = expectationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expectation not found with id: " + id));

        // Update audit point if changed
        if (!expectation.getAuditPoint().getId().equals(request.getAuditPointId())) {
            AuditPoint auditPoint = auditPointRepository.findById(request.getAuditPointId())
                    .orElseThrow(() -> new RuntimeException("Audit Point not found with id: " + request.getAuditPointId()));
            expectation.setAuditPoint(auditPoint);
        }

        expectation.setDescription(request.getDescription());
        expectation.setSortOrder(request.getSortOrder());

        Expectation savedExpectation = expectationRepository.save(expectation);
        return mapToResponse(savedExpectation);
    }

    // ====== DEACTIVATE EXPECTATION ======
    public void deactivateExpectation(Long id) {
        Expectation expectation = expectationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expectation not found with id: " + id));
        expectation.setActive(false);
        expectationRepository.save(expectation);
    }

    // ====== ACTIVATE EXPECTATION ======
    public void activateExpectation(Long id) {
        Expectation expectation = expectationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expectation not found with id: " + id));
        expectation.setActive(true);
        expectationRepository.save(expectation);
    }

    // ====== GET EXPECTATION ENTITY (for internal use) ======
    public Expectation getExpectationEntityById(Long id) {
        return expectationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expectation not found with id: " + id));
    }

    // ====== COUNT ACTIVE EXPECTATIONS BY ZONE ======
    public int countActiveExpectationsByZone(Long zoneId) {
        return expectationRepository.findByAuditPointZoneIdAndIsActiveTrueOrderByAuditPointSortOrderAscSortOrderAsc(zoneId).size();
    }

    // ====== MAP TO RESPONSE ======
    private ExpectationResponse mapToResponse(Expectation expectation) {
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