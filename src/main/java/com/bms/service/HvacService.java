package com.bms.service;

import com.bms.model.dto.HvacEquipmentDTO;
import com.bms.model.dto.HvacSetpointRequest;
import com.bms.model.dto.HvacZoneDTO;
import com.bms.model.entity.HvacEquipment;
import com.bms.model.entity.HvacZone;
import com.bms.model.enums.AlertCategory;
import com.bms.model.enums.AlertSeverity;
import com.bms.model.enums.EquipmentStatus;
import com.bms.model.enums.HvacMode;
import com.bms.model.enums.ZoneStatus;
import com.bms.protocol.bacnet.BacnetDriver;
import com.bms.repository.HvacEquipmentRepository;
import com.bms.repository.HvacZoneRepository;
import com.bms.websocket.BmsWebSocketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class HvacService {

    private final HvacZoneRepository      zoneRepo;
    private final HvacEquipmentRepository equipmentRepo;
    private final BacnetDriver            bacnetDriver;
    private final AlertService            alertService;
    private final BmsWebSocketService     wsService;

    // ─── Consultas ───────────────────────────────────────────

    public List<HvacZoneDTO> getAllZones() {
        return zoneRepo.findAll().stream().map(this::toZoneDTO).collect(Collectors.toList());
    }

    public List<HvacZoneDTO> getZonesByFloor(String floor) {
        return zoneRepo.findByFloor(floor).stream().map(this::toZoneDTO).collect(Collectors.toList());
    }

    public Optional<HvacZoneDTO> getZoneByCode(String code) {
        return zoneRepo.findByZoneCode(code).map(this::toZoneDTO);
    }

    public List<HvacEquipmentDTO> getAllEquipment() {
        return equipmentRepo.findAll().stream().map(this::toEquipmentDTO).collect(Collectors.toList());
    }

    public Double getAverageTemperature() {
        Double avg = zoneRepo.findAverageTemperature();
        return avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0;
    }

    public Double getTotalHvacPowerKw() {
        Double total = zoneRepo.sumTotalEnergyConsumption();
        return total != null ? total : 0.0;
    }

    // ─── Polling desde BACnet ─────────────────────────────────

    @Transactional
    public void pollAndUpdateZone(HvacZone zone) {
        if (zone.getBacnetDeviceId() == null) return;

        int devId   = zone.getBacnetDeviceId();
        int objInst = zone.getBacnetObjectInstance() != null ? zone.getBacnetObjectInstance() : 0;

        bacnetDriver.readAnalogValue(devId, objInst).ifPresent(temp -> {
            double rounded = Math.round(temp * 10.0) / 10.0;
            zone.setCurrentTemperature(rounded);
            checkTemperatureThreshold(zone);
        });

        bacnetDriver.readAnalogValue(devId, objInst + 1).ifPresent(hum ->
            zone.setCurrentHumidity(Math.round(hum * 10.0) / 10.0));

        bacnetDriver.readAnalogValue(devId, objInst + 2).ifPresent(co2 -> {
            zone.setCo2Ppm(co2.intValue());
            if (co2 > 1000) {
                alertService.createAlert(
                    "CO₂ Elevado — " + zone.getName(),
                    "Nivel: " + co2.intValue() + " ppm (límite 1000)",
                    AlertSeverity.WARNING, AlertCategory.HVAC,
                    zone.getZoneCode(), zone.getFloor()
                );
            }
        });

        zone.setLastUpdated(LocalDateTime.now());
        zoneRepo.save(zone);
        wsService.sendHvacUpdate(toZoneDTO(zone));
    }

    // ─── Comandos ─────────────────────────────────────────────

    @Transactional
    public boolean setTemperatureSetpoint(HvacSetpointRequest request) {
        HvacZone zone = zoneRepo.findById(request.getZoneId())
            .orElseThrow(() -> new RuntimeException("Zona no encontrada: " + request.getZoneId()));

        boolean success = true;

        if (request.getTemperature() != null && zone.getBacnetDeviceId() != null) {
            success = bacnetDriver.writeAnalogValue(
                zone.getBacnetDeviceId(),
                zone.getBacnetObjectInstance() != null ? zone.getBacnetObjectInstance() : 0,
                request.getTemperature(), 8
            );
            if (success) zone.setSetpointTemperature(request.getTemperature());
        }

        if (request.getMode() != null) {
            zone.setMode(HvacMode.valueOf(request.getMode()));
        }
        if (request.getFanSpeed() != null) zone.setFanSpeedLevel(request.getFanSpeed());
        if (request.getAutoMode() != null) zone.setAutoMode(request.getAutoMode());

        zone.setLastUpdated(LocalDateTime.now());
        zoneRepo.save(zone);
        wsService.sendHvacUpdate(toZoneDTO(zone));
        return success;
    }

    @Transactional
    public boolean setEquipmentPower(Long equipmentId, boolean turnOn) {
        HvacEquipment eq = equipmentRepo.findById(equipmentId)
            .orElseThrow(() -> new RuntimeException("Equipo no encontrado: " + equipmentId));

        boolean success = true;
        if (eq.getBacnetDeviceId() != null) {
            success = bacnetDriver.writeBinaryOutput(eq.getBacnetDeviceId(), 0, turnOn, 8);
        }

        eq.setEquipmentStatus(turnOn ? EquipmentStatus.ON : EquipmentStatus.OFF);
        eq.setLastUpdated(LocalDateTime.now());
        equipmentRepo.save(eq);
        return success;
    }

    // ─── Alertas por temperatura ──────────────────────────────

    private void checkTemperatureThreshold(HvacZone zone) {
        Double temp = zone.getCurrentTemperature();
        if (temp == null) return;

        if (temp > 28.0) {
            zone.setStatus(ZoneStatus.CRITICAL);
            alertService.createAlert(
                "Temperatura Crítica — " + zone.getName(),
                String.format("Temperatura: %.1f°C supera el límite de 28°C. Planta: %s", temp, zone.getFloor()),
                AlertSeverity.CRITICAL, AlertCategory.HVAC,
                zone.getZoneCode(), zone.getFloor()
            );
        } else if (temp > 26.0) {
            zone.setStatus(ZoneStatus.WARNING);
            alertService.createAlert(
                "Temperatura Alta — " + zone.getName(),
                String.format("Temperatura: %.1f°C supera el umbral de 26°C", temp),
                AlertSeverity.WARNING, AlertCategory.HVAC,
                zone.getZoneCode(), zone.getFloor()
            );
        } else if (temp < 18.0) {
            zone.setStatus(ZoneStatus.WARNING);
        } else {
            zone.setStatus(ZoneStatus.OK);
        }
    }

    // ─── Mappers ──────────────────────────────────────────────

    private HvacZoneDTO toZoneDTO(HvacZone z) {
        return HvacZoneDTO.builder()
            .id(z.getId())
            .zoneCode(z.getZoneCode())
            .name(z.getName())
            .floor(z.getFloor())
            .currentTemperature(z.getCurrentTemperature())
            .setpointTemperature(z.getSetpointTemperature())
            .currentHumidity(z.getCurrentHumidity())
            .fanSpeedLevel(z.getFanSpeedLevel())
            .co2Ppm(z.getCo2Ppm())
            .mode(z.getMode() != null ? z.getMode().name() : null)
            .status(z.getStatus() != null ? z.getStatus().name() : null)
            .autoMode(z.getAutoMode())
            .energyConsumptionKw(z.getEnergyConsumptionKw())
            .lastUpdated(z.getLastUpdated())
            .build();
    }

    private HvacEquipmentDTO toEquipmentDTO(HvacEquipment e) {
        return HvacEquipmentDTO.builder()
            .id(e.getId())
            .equipmentCode(e.getEquipmentCode())
            .name(e.getName())
            .type(e.getType() != null ? e.getType().name() : null)
            .floor(e.getFloor())
            .loadPercentage(e.getLoadPercentage())
            .cop(e.getCop())
            .powerConsumptionKw(e.getPowerConsumptionKw())
            .equipmentStatus(e.getEquipmentStatus() != null ? e.getEquipmentStatus().name() : null)
            .lastMaintenance(e.getLastMaintenance())
            .nextMaintenance(e.getNextMaintenance())
            .build();
    }
}
