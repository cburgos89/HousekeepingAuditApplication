package com.grainger.dc.housekeepingaudit.service;

import com.grainger.dc.housekeepingaudit.dto.response.DashboardSummaryResponse;
import com.grainger.dc.housekeepingaudit.dto.response.ZoneStatusResponse;
import com.grainger.dc.housekeepingaudit.entity.Audit;
import com.grainger.dc.housekeepingaudit.entity.Zone;
import com.grainger.dc.housekeepingaudit.repository.AuditRepository;
import com.grainger.dc.housekeepingaudit.repository.AuditResultRepository;
import com.grainger.dc.housekeepingaudit.repository.ZoneRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final ZoneRepository zoneRepository;
    private final AuditRepository auditRepository;
    private final AuditResultRepository auditResultRepository;

    public DashboardService(ZoneRepository zoneRepository,
                            AuditRepository auditRepository,
                            AuditResultRepository auditResultRepository) {
        this.zoneRepository = zoneRepository;
        this.auditRepository = auditRepository;
        this.auditResultRepository = auditResultRepository;
    }

    // ====== GET TODAY'S DASHBOARD SUMMARY ======
    public DashboardSummaryResponse getTodaysSummary() {
        return getSummaryByDate(LocalDate.now());
    }

    // ====== GET DASHBOARD SUMMARY BY DATE ======
    public DashboardSummaryResponse getSummaryByDate(LocalDate date) {
        List<Zone> activeZones = zoneRepository.findByActiveTrue();
        List<ZoneStatusResponse> zoneStatuses = new ArrayList<>();

        int zonesAudited = 0;
        int zonesPassed = 0;
        int zonesFailed = 0;

        for (Zone zone : activeZones) {
            ZoneStatusResponse status = new ZoneStatusResponse();
            status.setZoneId(zone.getId());
            status.setZoneName(zone.getName());

            // Check if audit exists for this zone on this date
            Audit audit = auditRepository.findByZoneIdAndAuditDate(zone.getId(), date)
                    .orElse(null);

            if (audit != null) {
                status.setAudited(true);
                status.setAuditId(audit.getId());
                status.setAuditDate(audit.getAuditDate());
                status.setAuditorName(audit.getAuditor().getFirstName() + " " + audit.getAuditor().getLastName());
                status.setScorePercentage(audit.getScorePercentage());
                status.setTotalFailures(audit.getTotalFailures());
                status.setOverallResult(audit.getOverallResult());
                status.setEdited(audit.isEdited());

                zonesAudited++;
                if ("PASS".equals(audit.getOverallResult())) {
                    zonesPassed++;
                } else {
                    zonesFailed++;
                }
            } else {
                status.setAudited(false);
            }

            zoneStatuses.add(status);
        }

        DashboardSummaryResponse response = new DashboardSummaryResponse();
        response.setDate(date);
        response.setTotalZones(activeZones.size());
        response.setZonesAudited(zonesAudited);
        response.setZonesPassed(zonesPassed);
        response.setZonesFailed(zonesFailed);
        response.setZonesNotAudited(activeZones.size() - zonesAudited);
        response.setZoneStatuses(zoneStatuses);

        return response;
    }

    // ====== GET ZONE STATUS FOR TODAY ======
    public ZoneStatusResponse getZoneStatusToday(Long zoneId) {
        return getZoneStatusByDate(zoneId, LocalDate.now());
    }

    // ====== GET ZONE STATUS BY DATE ======
    public ZoneStatusResponse getZoneStatusByDate(Long zoneId, LocalDate date) {
        Zone zone = zoneRepository.findById(zoneId)
                .orElseThrow(() -> new RuntimeException("Zone not found with id: " + zoneId));

        ZoneStatusResponse status = new ZoneStatusResponse();
        status.setZoneId(zone.getId());
        status.setZoneName(zone.getName());

        Audit audit = auditRepository.findByZoneIdAndAuditDate(zoneId, date)
                .orElse(null);

        if (audit != null) {
            status.setAudited(true);
            status.setAuditId(audit.getId());
            status.setAuditDate(audit.getAuditDate());
            status.setAuditorName(audit.getAuditor().getFirstName() + " " + audit.getAuditor().getLastName());
            status.setScorePercentage(audit.getScorePercentage());
            status.setTotalFailures(audit.getTotalFailures());
            status.setOverallResult(audit.getOverallResult());
            status.setEdited(audit.isEdited());
        } else {
            status.setAudited(false);
        }

        return status;
    }

    // ====== GET ZONE TREND (Last N Days) ======
    public List<ZoneStatusResponse> getZoneTrend(Long zoneId, int days) {
        Zone zone = zoneRepository.findById(zoneId)
                .orElseThrow(() -> new RuntimeException("Zone not found with id: " + zoneId));

        List<ZoneStatusResponse> trend = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (int i = 0; i < days; i++) {
            LocalDate date = today.minusDays(i);
            ZoneStatusResponse status = new ZoneStatusResponse();
            status.setZoneId(zone.getId());
            status.setZoneName(zone.getName());

            Audit audit = auditRepository.findByZoneIdAndAuditDate(zoneId, date)
                    .orElse(null);

            if (audit != null) {
                status.setAudited(true);
                status.setAuditId(audit.getId());
                status.setAuditDate(audit.getAuditDate());
                status.setAuditorName(audit.getAuditor().getFirstName() + " " + audit.getAuditor().getLastName());
                status.setScorePercentage(audit.getScorePercentage());
                status.setTotalFailures(audit.getTotalFailures());
                status.setOverallResult(audit.getOverallResult());
                status.setEdited(audit.isEdited());
            } else {
                status.setAudited(false);
                status.setAuditDate(date);
            }

            trend.add(status);
        }

        return trend;
    }

    // ====== GET TOP FAILING EXPECTATIONS ======
    public List<FailingExpectationResponse> getTopFailingExpectations(int days, int limit) {
        LocalDate startDate = LocalDate.now().minusDays(days);
        List<Object[]> results = auditResultRepository.findTopFailingExpectations(startDate);

        List<FailingExpectationResponse> failingExpectations = new ArrayList<>();
        int count = 0;

        for (Object[] row : results) {
            if (count >= limit) break;

            FailingExpectationResponse response = new FailingExpectationResponse();
            response.setExpectationId((Long) row[0]);
            response.setExpectationDescription((String) row[1]);
            response.setFailureCount(((Number) row[2]).intValue());

            failingExpectations.add(response);
            count++;
        }

        return failingExpectations;
    }

    // ====== GET WEEKLY SUMMARY ======
    public List<DashboardSummaryResponse> getWeeklySummary() {
        List<DashboardSummaryResponse> weeklySummary = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (int i = 0; i < 7; i++) {
            LocalDate date = today.minusDays(i);
            weeklySummary.add(getSummaryByDate(date));
        }

        return weeklySummary;
    }

    // ====== INNER CLASS FOR FAILING EXPECTATIONS ======
    public static class FailingExpectationResponse {
        private Long expectationId;
        private String expectationDescription;
        private int failureCount;

        public FailingExpectationResponse() {
        }

        public FailingExpectationResponse(Long expectationId, String expectationDescription, int failureCount) {
            this.expectationId = expectationId;
            this.expectationDescription = expectationDescription;
            this.failureCount = failureCount;
        }

        public Long getExpectationId() {
            return expectationId;
        }

        public void setExpectationId(Long expectationId) {
            this.expectationId = expectationId;
        }

        public String getExpectationDescription() {
            return expectationDescription;
        }

        public void setExpectationDescription(String expectationDescription) {
            this.expectationDescription = expectationDescription;
        }

        public int getFailureCount() {
            return failureCount;
        }

        public void setFailureCount(int failureCount) {
            this.failureCount = failureCount;
        }
    }
}