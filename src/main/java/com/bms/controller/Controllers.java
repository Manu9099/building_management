package com.bms.controller;

import com.bms.model.dto.*;
import com.bms.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// ============================================================
// LOGIN CONTROLLER
// ============================================================
@Controller
class LoginController {
    @GetMapping("/login")
    public String login() { return "login"; }
}

// ============================================================
// DASHBOARD CONTROLLER (Thymeleaf)
// ============================================================
@Controller
@RequiredArgsConstructor
class DashboardController {

    private final DashboardService  dashboardService;
    private final HvacService       hvacService;
    private final EnergyService     energyService;
    private final AlertService      alertService;
    private final LightingService   lightingService;
    private final SecurityService   securityService;

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("summary", dashboardService.getSummary());
        model.addAttribute("hvacZones", hvacService.getAllZones());
        model.addAttribute("energyDashboard", energyService.getDashboardData());
        model.addAttribute("activeAlerts", alertService.getActiveAlerts());
        return "dashboard/index";
    }

    @GetMapping("/hvac")
    public String hvac(Model model) {
        var equipment = hvacService.getAllEquipment();
        long activeEquip = equipment.stream().filter(e -> "ON".equals(e.getEquipmentStatus())).count();
        double totalPowerHvac = equipment.stream().mapToDouble(e -> e.getPowerConsumptionKw() != null ? e.getPowerConsumptionKw() : 0).sum();
        model.addAttribute("zones", hvacService.getAllZones());
        model.addAttribute("equipment", equipment);
        model.addAttribute("activeEquipCount", activeEquip);
        model.addAttribute("totalEquipCount", equipment.size());
        model.addAttribute("totalPowerHvac", totalPowerHvac);
        return "hvac/index";
    }

    @GetMapping("/lighting")
    public String lighting(Model model) {
        var circuits = lightingService.getAllCircuits();
        long motionCount = circuits.stream().filter(c -> Boolean.TRUE.equals(c.getMotionDetected())).count();
        model.addAttribute("circuits", circuits);
        model.addAttribute("totalPower", lightingService.getTotalActivePowerKw());
        model.addAttribute("activeCircuits", lightingService.countActiveCircuits());
        model.addAttribute("motionCount", motionCount);
        return "lighting/index";
    }

    @GetMapping("/security")
    public String security(Model model) {
        var doors = securityService.getAllDoors();
        long openDoors  = doors.stream().filter(d -> Boolean.TRUE.equals(d.getIsOpen())).count();
        long alarmDoors = doors.stream().filter(d -> Boolean.TRUE.equals(d.getAlarmActive())).count();
        model.addAttribute("doors", doors);
        model.addAttribute("logs", securityService.getRecentAccessLogs(50));
        model.addAttribute("openDoors", openDoors);
        model.addAttribute("alarmDoors", alarmDoors);
        return "security/index";
    }

    @GetMapping("/energy")
    public String energy(Model model) {
        var meters = energyService.getAllMeters();
        double totalActivePower = meters.stream().mapToDouble(m -> m.getActivePowerKw() != null ? m.getActivePowerKw() : 0).sum();
        double totalEnergy      = meters.stream().mapToDouble(m -> m.getTotalEnergyKwh() != null ? m.getTotalEnergyKwh() : 0).sum();
        long   activeMeters     = meters.stream().filter(m -> "ACTIVE".equals(m.getStatus())).count();
        model.addAttribute("meters", meters);
        model.addAttribute("totalActivePower", totalActivePower);
        model.addAttribute("totalEnergy", totalEnergy);
        model.addAttribute("activeMeters", activeMeters);
        return "energy/index";
    }

    @GetMapping("/alerts")
    public String alerts(Model model) {
        var alerts = alertService.getActiveAlerts();
        long unacked = alerts.stream().filter(a -> !Boolean.TRUE.equals(a.getAcknowledged())).count();
        model.addAttribute("alerts", alerts);
        model.addAttribute("totalActive", alertService.countActiveAlerts());
        model.addAttribute("totalCritical", alertService.countCriticalAlerts());
        model.addAttribute("unacknowledged", unacked);
        return "alerts/index";
    }
}

// ============================================================
// HVAC REST CONTROLLER
// ============================================================
@RestController
@RequestMapping("/api/hvac")
@RequiredArgsConstructor
class HvacController {

    private final HvacService hvacService;

    @GetMapping("/zones")
    public ResponseEntity<List<HvacZoneDTO>> getAllZones() {
        return ResponseEntity.ok(hvacService.getAllZones());
    }

    @GetMapping("/zones/floor/{floor}")
    public ResponseEntity<List<HvacZoneDTO>> getZonesByFloor(@PathVariable String floor) {
        return ResponseEntity.ok(hvacService.getZonesByFloor(floor));
    }

    @GetMapping("/zones/{code}")
    public ResponseEntity<HvacZoneDTO> getZone(@PathVariable String code) {
        return hvacService.getZoneByCode(code)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/equipment")
    public ResponseEntity<List<HvacEquipmentDTO>> getAllEquipment() {
        return ResponseEntity.ok(hvacService.getAllEquipment());
    }

    @PostMapping("/zones/setpoint")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    public ResponseEntity<Map<String, Object>> setSetpoint(@RequestBody HvacSetpointRequest req) {
        boolean success = hvacService.setTemperatureSetpoint(req);
        return ResponseEntity.ok(Map.of(
            "success", success,
            "message", success ? "Setpoint actualizado" : "Error al escribir dispositivo",
            "zoneId", req.getZoneId()
        ));
    }

    @PostMapping("/equipment/{id}/power")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> controlEquipment(
        @PathVariable Long id,
        @RequestParam boolean turnOn
    ) {
        boolean success = hvacService.setEquipmentPower(id, turnOn);
        return ResponseEntity.ok(Map.of("success", success, "equipmentId", id, "state", turnOn));
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        return ResponseEntity.ok(Map.of(
            "averageTemperature", hvacService.getAverageTemperature(),
            "totalPowerKw", hvacService.getTotalHvacPowerKw()
        ));
    }
}

// ============================================================
// LIGHTING REST CONTROLLER
// ============================================================
@RestController
@RequestMapping("/api/lighting")
@RequiredArgsConstructor
class LightingController {

    private final LightingService lightingService;

    @GetMapping("/circuits")
    public ResponseEntity<List<LightingCircuitDTO>> getAllCircuits() {
        return ResponseEntity.ok(lightingService.getAllCircuits());
    }

    @GetMapping("/circuits/floor/{floor}")
    public ResponseEntity<List<LightingCircuitDTO>> getCircuitsByFloor(@PathVariable String floor) {
        return ResponseEntity.ok(lightingService.getCircuitsByFloor(floor));
    }

    @PostMapping("/command")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    public ResponseEntity<Map<String, Object>> executeCommand(@RequestBody LightingCommandRequest cmd) {
        boolean success = lightingService.executeCommand(cmd);
        return ResponseEntity.ok(Map.of("success", success, "circuitId", cmd.getCircuitId()));
    }

    @PostMapping("/all-off")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    public ResponseEntity<Map<String, Object>> turnAllOff() {
        int count = lightingService.turnAllOff();
        return ResponseEntity.ok(Map.of("success", true, "circuitsOff", count));
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        return ResponseEntity.ok(Map.of(
            "activeCircuits", lightingService.countActiveCircuits(),
            "totalPowerKw", lightingService.getTotalActivePowerKw()
        ));
    }
}

// ============================================================
// SECURITY REST CONTROLLER
// ============================================================
@RestController
@RequestMapping("/api/security")
@RequiredArgsConstructor
class SecurityController {

    private final SecurityService securityService;

    @GetMapping("/access-logs")
    public ResponseEntity<List<AccessLogDTO>> getRecentLogs(
        @RequestParam(defaultValue = "50") int limit
    ) {
        return ResponseEntity.ok(securityService.getRecentAccessLogs(limit));
    }

    @GetMapping("/doors")
    public ResponseEntity<List<AccessDoorDTO>> getAllDoors() {
        return ResponseEntity.ok(securityService.getAllDoors());
    }

    @PostMapping("/doors/{doorCode}/unlock")
    @PreAuthorize("hasAnyRole('ADMIN', 'SECURITY')")
    public ResponseEntity<Map<String, Object>> unlockDoor(
        @PathVariable String doorCode,
        @RequestParam String operator
    ) {
        boolean success = securityService.unlockDoor(doorCode, operator);
        return ResponseEntity.ok(Map.of("success", success, "door", doorCode));
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        return ResponseEntity.ok(Map.of("doorsLocked", securityService.countLockedDoors()));
    }
}

// ============================================================
// ENERGY REST CONTROLLER
// ============================================================
@RestController
@RequestMapping("/api/energy")
@RequiredArgsConstructor
class EnergyController {

    private final EnergyService energyService;

    @GetMapping("/meters")
    public ResponseEntity<List<EnergyMeterDTO>> getAllMeters() {
        return ResponseEntity.ok(energyService.getAllMeters());
    }

    @GetMapping("/dashboard")
    public ResponseEntity<EnergyDashboardDTO> getDashboard() {
        return ResponseEntity.ok(energyService.getDashboardData());
    }
}

// ============================================================
// ALERTS REST CONTROLLER
// ============================================================
@RestController
@RequestMapping("/api/alerts")
@RequiredArgsConstructor
class AlertController {

    private final AlertService alertService;

    @GetMapping
    public ResponseEntity<List<AlertDTO>> getActiveAlerts() {
        return ResponseEntity.ok(alertService.getActiveAlerts());
    }

    @PostMapping("/{id}/acknowledge")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'SECURITY')")
    public ResponseEntity<Map<String, Object>> acknowledge(
        @PathVariable Long id,
        @RequestParam String operator
    ) {
        alertService.acknowledgeAlert(id, operator);
        return ResponseEntity.ok(Map.of("success", true, "alertId", id));
    }

    @PostMapping("/{id}/resolve")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    public ResponseEntity<Map<String, Object>> resolve(@PathVariable Long id) {
        alertService.resolveAlert(id);
        return ResponseEntity.ok(Map.of("success", true, "alertId", id));
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        return ResponseEntity.ok(Map.of(
            "active", alertService.countActiveAlerts(),
            "critical", alertService.countCriticalAlerts()
        ));
    }
}

// ============================================================
// DASHBOARD API CONTROLLER (para AJAX)
// ============================================================
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
class DashboardApiController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    public ResponseEntity<DashboardSummaryDTO> getSummary() {
        return ResponseEntity.ok(dashboardService.getSummary());
    }
}
