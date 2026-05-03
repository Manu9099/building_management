package com.bms.service;

import com.bms.model.dto.DashboardSummaryDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardService {

    private final HvacService     hvacService;
    private final EnergyService   energyService;
    private final LightingService lightingService;
    private final SecurityService securityService;
    private final AlertService    alertService;

    @Value("${bms.building.max-occupancy:500}")
    private int maxOccupancy;

    public DashboardSummaryDTO getSummary() {
        int occupancy     = 340;
        long active       = alertService.countActiveAlerts();
        long critical     = alertService.countCriticalAlerts();
        double totalKw    = energyService.getDashboardData().getTotalConsumptionKw();
        double solarKw    = energyService.getDashboardData().getSolarGenerationKw();
        double avgTemp    = hvacService.getAverageTemperature();
        long lights       = lightingService.countActiveCircuits();
        long doors        = securityService.countLockedDoors();
        double occPercent = Math.round((double) occupancy / maxOccupancy * 100 * 10.0) / 10.0;
        String status     = critical > 0 ? "CRITICAL" : active > 3 ? "WARNING" : "NORMAL";

        return DashboardSummaryDTO.builder()
            .avgTemperature(avgTemp)
            .totalEnergyKw(totalKw)
            .solarEnergyKw(solarKw)
            .activeAlerts(active)
            .criticalAlerts(critical)
            .occupancy(occupancy)
            .maxOccupancy(maxOccupancy)
            .occupancyPercent(occPercent)
            .lightCircuitsOn(lights)
            .doorsLocked(doors)
            .buildingStatus(status)
            .lastUpdated(LocalDateTime.now())
            .build();
    }
}
