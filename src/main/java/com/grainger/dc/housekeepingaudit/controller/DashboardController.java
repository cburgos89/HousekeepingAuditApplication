package com.grainger.dc.housekeepingaudit.controller;

import com.grainger.dc.housekeepingaudit.dto.response.DashboardSummaryResponse;
import com.grainger.dc.housekeepingaudit.dto.response.ZoneStatusResponse;
import com.grainger.dc.housekeepingaudit.service.DashboardService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    // ====== GET TODAY'S SUMMARY ======
    @GetMapping("/summary")
    public ResponseEntity<DashboardSummaryResponse> getTodaysSummary() {
        DashboardSummaryResponse summary = dashboardService.getTodaysSummary();
        return ResponseEntity.ok(summary);
    }

    // ====== GET SUMMARY BY DATE ======
    @GetMapping("/summary/{date}")
    public ResponseEntity<DashboardSummaryResponse> getSummaryByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        DashboardSummaryResponse summary = dashboardService.getSummaryByDate(date);
        return ResponseEntity.ok(summary);
    }

    // ====== GET ZONE STATUS FOR TODAY ======
    @GetMapping("/zone/{zoneId}/status")
    public ResponseEntity<ZoneStatusResponse> getZoneStatusToday(@PathVariable Long zoneId) {
        ZoneStatusResponse status = dashboardService.getZoneStatusToday(zoneId);
        return ResponseEntity.ok(status);
    }

    // ====== GET ZONE STATUS BY DATE ======
    @GetMapping("/zone/{zoneId}/status/{date}")
    public ResponseEntity<ZoneStatusResponse> getZoneStatusByDate(
            @PathVariable Long zoneId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        ZoneStatusResponse status = dashboardService.getZoneStatusByDate(zoneId, date);
        return ResponseEntity.ok(status);
    }

    // ====== GET ZONE TREND (Last 7 Days) ======
    @GetMapping("/zone/{zoneId}/trend")
    public ResponseEntity<List<ZoneStatusResponse>> getZoneTrend(@PathVariable Long zoneId) {
        List<ZoneStatusResponse> trend = dashboardService.getZoneTrend(zoneId, 7);
        return ResponseEntity.ok(trend);
    }

    // ====== GET ZONE TREND (Last N Days) ======
    @GetMapping("/zone/{zoneId}/trend/{days}")
    public ResponseEntity<List<ZoneStatusResponse>> getZoneTrendDays(@PathVariable Long zoneId,
                                                                     @PathVariable int days) {
        List<ZoneStatusResponse> trend = dashboardService.getZoneTrend(zoneId, days);
        return ResponseEntity.ok(trend);
    }

    // ====== GET TOP FAILING EXPECTATIONS (Last 30 Days) ======
    @GetMapping("/failures")
    public ResponseEntity<List<DashboardService.FailingExpectationResponse>> getTopFailingExpectations() {
        List<DashboardService.FailingExpectationResponse> failures =
                dashboardService.getTopFailingExpectations(30, 10);
        return ResponseEntity.ok(failures);
    }

    // ====== GET TOP FAILING EXPECTATIONS (Custom) ======
    @GetMapping("/failures/{days}/{limit}")
    public ResponseEntity<List<DashboardService.FailingExpectationResponse>> getTopFailingExpectationsCustom(
            @PathVariable int days,
            @PathVariable int limit) {
        List<DashboardService.FailingExpectationResponse> failures =
                dashboardService.getTopFailingExpectations(days, limit);
        return ResponseEntity.ok(failures);
    }

    // ====== GET WEEKLY SUMMARY ======
    @GetMapping("/weekly")
    public ResponseEntity<List<DashboardSummaryResponse>> getWeeklySummary() {
        List<DashboardSummaryResponse> weeklySummary = dashboardService.getWeeklySummary();
        return ResponseEntity.ok(weeklySummary);
    }
}