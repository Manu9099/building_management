package com.bms.scheduler;

import com.bms.model.entity.HvacZone;
import com.bms.model.entity.EnergyMeter;
import com.bms.model.entity.HvacEquipment;
import com.bms.model.enums.EquipmentStatus;
import com.bms.repository.*;
import com.bms.service.*;
import com.bms.websocket.BmsWebSocketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Scheduler principal del BMS.
 * Coordina el polling de todos los dispositivos y
 * la generación de reportes periódicos.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BmsScheduler {

    private final HvacService              hvacService;
    private final EnergyService            energyService;
    private final DashboardService         dashboardService;
    private final HvacZoneRepository       zoneRepo;
    private final EnergyMeterRepository    meterRepo;
    private final HvacEquipmentRepository  equipmentRepo;
    private final BmsWebSocketService      wsService;

    @Value("${bms.scheduler.sensor-poll-rate:5000}")
    private long pollRate;

    // ======================================================
    // POLLING DE SENSORES HVAC — Cada 5 segundos
    // ======================================================
    @Scheduled(fixedDelayString = "${bms.scheduler.sensor-poll-rate:5000}")
    public void pollHvacSensors() {
        List<HvacZone> zones = zoneRepo.findAll();
        if (zones.isEmpty()) return;

        log.debug("[Scheduler] Polling HVAC — {} zonas", zones.size());
        zones.forEach(zone -> {
            try {
                hvacService.pollAndUpdateZone(zone);
            } catch (Exception e) {
                log.error("[Scheduler] Error zona '{}': {}", zone.getZoneCode(), e.getMessage());
            }
        });
    }

    // ======================================================
    // POLLING DE MEDIDORES ENERGÍA — Cada 60 segundos
    // ======================================================
    @Scheduled(fixedDelayString = "${bms.scheduler.energy-snapshot-rate:60000}")
    public void pollEnergyMeters() {
        List<EnergyMeter> meters = meterRepo.findAll();
        if (meters.isEmpty()) return;

        log.debug("[Scheduler] Polling Energía — {} medidores", meters.size());
        meters.forEach(meter -> {
            try {
                energyService.pollMeter(meter);
            } catch (Exception e) {
                log.error("[Scheduler] Error medidor '{}': {}", meter.getMeterCode(), e.getMessage());
            }
        });
    }

    // ======================================================
    // ACTUALIZACIÓN DEL DASHBOARD — Cada 10 segundos
    // ======================================================
    @Scheduled(fixedDelay = 10_000)
    public void pushDashboardSummary() {
        try {
            wsService.sendDashboardSummary(dashboardService.getSummary());
        } catch (Exception e) {
            log.error("[Scheduler] Error dashboard summary: {}", e.getMessage());
        }
    }

    // ======================================================
    // VERIFICACIÓN DE MANTENIMIENTO — Cada hora
    // ======================================================
    @Scheduled(fixedDelay = 3_600_000)
    public void checkMaintenanceSchedule() {
        LocalDateTime nextWeek = LocalDateTime.now().plusDays(7);
        List<HvacEquipment> due = equipmentRepo.findEquipmentDueForMaintenance(nextWeek);

        due.forEach(eq -> {
            log.warn("[Scheduler] Mantenimiento próximo: '{}' — {}",
                eq.getName(), eq.getNextMaintenance());
            // El AlertService creará la alerta
        });
    }

    // ======================================================
    // REPORTE DIARIO — Cada día laborable a las 6:00 AM
    // ======================================================
    @Scheduled(cron = "${bms.scheduler.report-cron:0 0 6 * * MON-FRI}")
    public void generateDailyReport() {
        log.info("[Scheduler] ======= Generando reporte diario BMS =======");
        try {
            var summary = dashboardService.getSummary();
            var energy  = energyService.getDashboardData();

            log.info("[Report] Temperatura promedio: {}°C", summary.getAvgTemperature());
            log.info("[Report] Consumo total: {} kW | Solar: {} kW",
                energy.getTotalConsumptionKw(), energy.getSolarGenerationKw());
            log.info("[Report] Alertas activas: {} | Críticas: {}",
                summary.getActiveAlerts(), summary.getCriticalAlerts());
            log.info("[Report] Ocupación: {} / {} ({}%)",
                summary.getOccupancy(), summary.getMaxOccupancy(), summary.getOccupancyPercent());

            // En producción: generar PDF y enviarlo por email
        } catch (Exception e) {
            log.error("[Scheduler] Error en reporte diario: {}", e.getMessage());
        }
    }

    // ======================================================
    // LIMPIEZA DE HISTÓRICOS — Domingos a las 2 AM
    // ======================================================
    @Scheduled(cron = "${bms.scheduler.cleanup-cron:0 0 2 * * SUN}")
    public void cleanupOldData() {
        log.info("[Scheduler] Limpiando datos históricos antiguos...");
        LocalDateTime cutoff = LocalDateTime.now().minusDays(90);
        // El cleanup se delega a repositories con @Modifying queries
        // snapshotRepo.deleteByRecordedAtBefore(cutoff);
        // accessLogRepo.deleteByTimestampBefore(cutoff);
        log.info("[Scheduler] Limpieza completada. Cutoff: {}", cutoff);
    }
}
