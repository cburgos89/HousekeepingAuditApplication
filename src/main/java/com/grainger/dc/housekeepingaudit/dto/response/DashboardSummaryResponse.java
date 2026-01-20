package com.grainger.dc.housekeepingaudit.dto.response;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DashboardSummaryResponse {

    private LocalDate date;
    private int totalZones;
    private int zonesAudited;
    private int zonesPassed;
    private int zonesFailed;
    private int zonesNotAudited;
    private List<ZoneStatusResponse> zoneStatuses = new ArrayList<>();

    // ====== CONSTRUCTORS ======

    public DashboardSummaryResponse() {
    }

    public DashboardSummaryResponse(LocalDate date, int totalZones, int zonesAudited,
                                    int zonesPassed, int zonesFailed, int zonesNotAudited,
                                    List<ZoneStatusResponse> zoneStatuses) {
        this.date = date;
        this.totalZones = totalZones;
        this.zonesAudited = zonesAudited;
        this.zonesPassed = zonesPassed;
        this.zonesFailed = zonesFailed;
        this.zonesNotAudited = zonesNotAudited;
        this.zoneStatuses = zoneStatuses;
    }

    // ====== GETTERS AND SETTERS ======

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public int getTotalZones() {
        return totalZones;
    }

    public void setTotalZones(int totalZones) {
        this.totalZones = totalZones;
    }

    public int getZonesAudited() {
        return zonesAudited;
    }

    public void setZonesAudited(int zonesAudited) {
        this.zonesAudited = zonesAudited;
    }

    public int getZonesPassed() {
        return zonesPassed;
    }

    public void setZonesPassed(int zonesPassed) {
        this.zonesPassed = zonesPassed;
    }

    public int getZonesFailed() {
        return zonesFailed;
    }

    public void setZonesFailed(int zonesFailed) {
        this.zonesFailed = zonesFailed;
    }

    public int getZonesNotAudited() {
        return zonesNotAudited;
    }

    public void setZonesNotAudited(int zonesNotAudited) {
        this.zonesNotAudited = zonesNotAudited;
    }

    public List<ZoneStatusResponse> getZoneStatuses() {
        return zoneStatuses;
    }

    public void setZoneStatuses(List<ZoneStatusResponse> zoneStatuses) {
        this.zoneStatuses = zoneStatuses;
    }
}