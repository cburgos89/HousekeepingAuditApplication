package com.grainger.dc.housekeepingaudit.service;

import com.grainger.dc.housekeepingaudit.dto.request.AuditResultRequest;
import com.grainger.dc.housekeepingaudit.dto.request.CreateAuditRequest;
import com.grainger.dc.housekeepingaudit.dto.request.UpdateAuditRequest;
import com.grainger.dc.housekeepingaudit.dto.response.AuditResponse;
import com.grainger.dc.housekeepingaudit.dto.response.AuditResultResponse;
import com.grainger.dc.housekeepingaudit.dto.response.AuditSummaryResponse;
import com.grainger.dc.housekeepingaudit.entity.*;
import com.grainger.dc.housekeepingaudit.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class AuditService {

    private static final BigDecimal PASS_THRESHOLD = new BigDecimal("85.00");

    private final AuditRepository auditRepository;
    private final AuditResultRepository auditResultRepository;
    private final ZoneRepository zoneRepository;
    private final UserRepository userRepository;
    private final ExpectationRepository expectationRepository;

    public AuditService(AuditRepository auditRepository,
                        AuditResultRepository auditResultRepository,
                        ZoneRepository zoneRepository,
                        UserRepository userRepository,
                        ExpectationRepository expectationRepository) {
        this.auditRepository = auditRepository;
        this.auditResultRepository = auditResultRepository;
        this.zoneRepository = zoneRepository;
        this.userRepository = userRepository;
        this.expectationRepository = expectationRepository;
    }

    // ====== GET ALL AUDITS ======
    public List<AuditSummaryResponse> getAllAudits() {
        return auditRepository.findAll().stream()
                .map(this::mapToSummaryResponse)
                .collect(Collectors.toList());
    }

    // ====== GET AUDIT BY ID ======
    public AuditResponse getAuditById(Long id) {
        Audit audit = auditRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Audit not found with id: " + id));
        return mapToResponse(audit);
    }

    // ====== GET AUDITS BY ZONE ======
    public List<AuditSummaryResponse> getAuditsByZone(Long zoneId) {
        return auditRepository.findByZoneIdOrderByAuditDateDesc(zoneId).stream()
                .map(this::mapToSummaryResponse)
                .collect(Collectors.toList());
    }

    // ====== GET AUDITS BY DATE ======
    public List<AuditSummaryResponse> getAuditsByDate(LocalDate date) {
        return auditRepository.findByAuditDate(date).stream()
                .map(this::mapToSummaryResponse)
                .collect(Collectors.toList());
    }

    // ====== GET TODAY'S AUDITS ======
    public List<AuditSummaryResponse> getTodaysAudits() {
        return getAuditsByDate(LocalDate.now());
    }

    // ====== GET AUDITS BY AUDITOR ======
    public List<AuditSummaryResponse> getAuditsByAuditor(Long auditorId) {
        return auditRepository.findByAuditorId(auditorId).stream()
                .map(this::mapToSummaryResponse)
                .collect(Collectors.toList());
    }

    // ====== GET AUDITS BY DATE RANGE ======
    public List<AuditSummaryResponse> getAuditsByDateRange(LocalDate startDate, LocalDate endDate) {
        return auditRepository.findByAuditDateBetweenOrderByAuditDateDesc(startDate, endDate).stream()
                .map(this::mapToSummaryResponse)
                .collect(Collectors.toList());
    }

    // ====== GET AUDIT BY ZONE AND DATE ======
    public AuditResponse getAuditByZoneAndDate(Long zoneId, LocalDate date) {
        Audit audit = auditRepository.findByZoneIdAndAuditDate(zoneId, date)
                .orElse(null);
        return audit != null ? mapToResponse(audit) : null;
    }

    // ====== CHECK IF AUDIT EXISTS ======
    public boolean auditExists(Long zoneId, LocalDate date) {
        return auditRepository.existsByZoneIdAndAuditDate(zoneId, date);
    }

    // ====== CREATE AUDIT ======
    public AuditResponse createAudit(CreateAuditRequest request, Long auditorId) {
        // Check if audit already exists for this zone and date
        if (auditRepository.existsByZoneIdAndAuditDate(request.getZoneId(), request.getAuditDate())) {
            throw new RuntimeException("Audit already exists for zone " + request.getZoneId() +
                    " on date " + request.getAuditDate());
        }

        Zone zone = zoneRepository.findById(request.getZoneId())
                .orElseThrow(() -> new RuntimeException("Zone not found with id: " + request.getZoneId()));

        User auditor = userRepository.findById(auditorId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + auditorId));

        // Create audit
        Audit audit = new Audit();
        audit.setZone(zone);
        audit.setAuditor(auditor);
        audit.setAuditDate(request.getAuditDate());
        audit.setNotes(request.getNotes());
        audit.setCreatedBy(auditor);
        audit.setEdited(false);

        // Save audit first to get ID
        Audit savedAudit = auditRepository.save(audit);

        // Create audit results
        List<AuditResult> results = new ArrayList<>();
        for (AuditResultRequest resultRequest : request.getResults()) {
            Expectation expectation = expectationRepository.findById(resultRequest.getExpectationId())
                    .orElseThrow(() -> new RuntimeException("Expectation not found with id: " + resultRequest.getExpectationId()));

            AuditResult result = new AuditResult();
            result.setAudit(savedAudit);
            result.setExpectation(expectation);
            result.setRating(resultRequest.getRating());
            result.setPoints(resultRequest.getRating().equals("G") ? 1 : 0);
            result.setNotes(resultRequest.getNotes());

            results.add(result);
        }

        // Save all results
        auditResultRepository.saveAll(results);

        // Calculate and update scores
        calculateAndUpdateScores(savedAudit);

        // Refresh and return
        Audit finalAudit = auditRepository.findById(savedAudit.getId())
                .orElseThrow(() -> new RuntimeException("Audit not found after save"));
        return mapToResponse(finalAudit);
    }

    // ====== UPDATE AUDIT ======
    public AuditResponse updateAudit(Long id, UpdateAuditRequest request, Long updatedById) {
        Audit audit = auditRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Audit not found with id: " + id));

        User updatedBy = userRepository.findById(updatedById)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + updatedById));

        // Update notes
        audit.setNotes(request.getNotes());
        audit.setUpdatedBy(updatedBy);
        audit.setEdited(true);

        // Delete existing results
        List<AuditResult> existingResults = auditResultRepository.findByAuditId(id);
        auditResultRepository.deleteAll(existingResults);

        // Create new results
        List<AuditResult> newResults = new ArrayList<>();
        for (AuditResultRequest resultRequest : request.getResults()) {
            Expectation expectation = expectationRepository.findById(resultRequest.getExpectationId())
                    .orElseThrow(() -> new RuntimeException("Expectation not found with id: " + resultRequest.getExpectationId()));

            AuditResult result = new AuditResult();
            result.setAudit(audit);
            result.setExpectation(expectation);
            result.setRating(resultRequest.getRating());
            result.setPoints(resultRequest.getRating().equals("G") ? 1 : 0);
            result.setNotes(resultRequest.getNotes());

            newResults.add(result);
        }

        // Save all new results
        auditResultRepository.saveAll(newResults);

        // Calculate and update scores
        Audit savedAudit = auditRepository.save(audit);
        calculateAndUpdateScores(savedAudit);

        // Refresh and return
        Audit finalAudit = auditRepository.findById(savedAudit.getId())
                .orElseThrow(() -> new RuntimeException("Audit not found after update"));
        return mapToResponse(finalAudit);
    }

    // ====== DELETE AUDIT ======
    public void deleteAudit(Long id) {
        Audit audit = auditRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Audit not found with id: " + id));

        // Delete results first
        List<AuditResult> results = auditResultRepository.findByAuditId(id);
        auditResultRepository.deleteAll(results);

        // Delete audit
        auditRepository.delete(audit);
    }

    // ====== CALCULATE AND UPDATE SCORES ======
    private void calculateAndUpdateScores(Audit audit) {
        List<AuditResult> results = auditResultRepository.findByAuditId(audit.getId());

        int totalPoints = 0;
        int maxPoints = results.size();
        int totalFailures = 0;

        for (AuditResult result : results) {
            totalPoints += result.getPoints();
            if (result.getRating().equals("R")) {
                totalFailures++;
            }
        }

        // Calculate percentage
        BigDecimal scorePercentage = BigDecimal.ZERO;
        if (maxPoints > 0) {
            scorePercentage = new BigDecimal(totalPoints)
                    .divide(new BigDecimal(maxPoints), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"))
                    .setScale(2, RoundingMode.HALF_UP);
        }

        // Determine overall result (85% threshold)
        String overallResult = scorePercentage.compareTo(PASS_THRESHOLD) >= 0 ? "PASS" : "FAIL";

        // Update audit
        audit.setTotalPoints(totalPoints);
        audit.setMaxPoints(maxPoints);
        audit.setScorePercentage(scorePercentage);
        audit.setTotalFailures(totalFailures);
        audit.setOverallResult(overallResult);

        auditRepository.save(audit);
    }

    // ====== MAP TO RESPONSE ======
    private AuditResponse mapToResponse(Audit audit) {
        AuditResponse response = new AuditResponse();
        response.setId(audit.getId());
        response.setZoneId(audit.getZone().getId());
        response.setZoneName(audit.getZone().getName());
        response.setAuditorId(audit.getAuditor().getId());
        response.setAuditorName(audit.getAuditor().getFirstName() + " " + audit.getAuditor().getLastName());
        response.setAuditDate(audit.getAuditDate());
        response.setTotalPoints(audit.getTotalPoints());
        response.setMaxPoints(audit.getMaxPoints());
        response.setScorePercentage(audit.getScorePercentage());
        response.setTotalFailures(audit.getTotalFailures());
        response.setOverallResult(audit.getOverallResult());
        response.setNotes(audit.getNotes());
        response.setCreatedAt(audit.getCreatedAt());
        response.setCreatedById(audit.getCreatedBy().getId());
        response.setCreatedByName(audit.getCreatedBy().getFirstName() + " " + audit.getCreatedBy().getLastName());
        response.setUpdatedAt(audit.getUpdatedAt());
        response.setEdited(audit.isEdited());

        if (audit.getUpdatedBy() != null) {
            response.setUpdatedById(audit.getUpdatedBy().getId());
            response.setUpdatedByName(audit.getUpdatedBy().getFirstName() + " " + audit.getUpdatedBy().getLastName());
        }

        // Map audit results
        List<AuditResult> results = auditResultRepository.findByAuditId(audit.getId());
        List<AuditResultResponse> resultResponses = results.stream()
                .map(this::mapResultToResponse)
                .collect(Collectors.toList());
        response.setResults(resultResponses);

        return response;
    }

    // ====== MAP TO SUMMARY RESPONSE ======
    private AuditSummaryResponse mapToSummaryResponse(Audit audit) {
        AuditSummaryResponse response = new AuditSummaryResponse();
        response.setId(audit.getId());
        response.setZoneId(audit.getZone().getId());
        response.setZoneName(audit.getZone().getName());
        response.setAuditorName(audit.getAuditor().getFirstName() + " " + audit.getAuditor().getLastName());
        response.setAuditDate(audit.getAuditDate());
        response.setScorePercentage(audit.getScorePercentage());
        response.setTotalFailures(audit.getTotalFailures());
        response.setOverallResult(audit.getOverallResult());
        response.setEdited(audit.isEdited());
        return response;
    }

    // ====== MAP RESULT TO RESPONSE ======
    private AuditResultResponse mapResultToResponse(AuditResult result) {
        AuditResultResponse response = new AuditResultResponse();
        response.setId(result.getId());
        response.setAuditId(result.getAudit().getId());
        response.setExpectationId(result.getExpectation().getId());
        response.setExpectationDescription(result.getExpectation().getDescription());
        response.setAuditPointId(result.getExpectation().getAuditPoint().getId());
        response.setAuditPointName(result.getExpectation().getAuditPoint().getName());
        response.setRating(result.getRating());
        response.setPoints(result.getPoints());
        response.setNotes(result.getNotes());
        response.setCreatedAt(result.getCreatedAt());
        return response;
    }
}