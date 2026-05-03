package com.bms.service;

import com.bms.model.dto.*;
import com.bms.model.entity.LightingCircuit;
import com.bms.protocol.modbus.ModbusDriver;
import com.bms.repository.LightingCircuitRepository;
import com.bms.websocket.BmsWebSocketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LightingService {

    private final LightingCircuitRepository circuitRepo;
    private final ModbusDriver              modbusDriver;
    private final BmsWebSocketService       wsService;

    public List<LightingCircuitDTO> getAllCircuits() {
        return circuitRepo.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<LightingCircuitDTO> getCircuitsByFloor(String floor) {
        return circuitRepo.findByFloor(floor).stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional
    public boolean executeCommand(LightingCommandRequest cmd) {
        LightingCircuit circuit = circuitRepo.findById(cmd.getCircuitId())
            .orElseThrow(() -> new RuntimeException("Circuito no encontrado: " + cmd.getCircuitId()));

        boolean success = true;

        if (cmd.getTurnOn() != null && circuit.getModbusHost() != null) {
            success = modbusDriver.writeCoil(
                circuit.getModbusHost(),
                circuit.getModbusPort() != null ? circuit.getModbusPort() : 502,
                1, 0, cmd.getTurnOn()
            );
            if (success) circuit.setIsOn(cmd.getTurnOn());
        }

        if (cmd.getDimmerLevel() != null && circuit.getModbusHost() != null) {
            modbusDriver.writeSingleRegister(
                circuit.getModbusHost(),
                circuit.getModbusPort() != null ? circuit.getModbusPort() : 502,
                1, 1, cmd.getDimmerLevel()
            );
            circuit.setDimmerLevel(cmd.getDimmerLevel());
        }

        if (cmd.getAutoMode() != null) circuit.setAutoMode(cmd.getAutoMode());

        circuit.setLastUpdated(LocalDateTime.now());
        circuitRepo.save(circuit);
        wsService.sendLightingUpdate(toDTO(circuit));
        return success;
    }

    @Transactional
    public int turnAllOff() {
        List<LightingCircuit> active = circuitRepo.findByIsOn(true);
        for (LightingCircuit c : active) {
            if (c.getModbusHost() != null) {
                modbusDriver.writeCoil(c.getModbusHost(),
                    c.getModbusPort() != null ? c.getModbusPort() : 502, 1, 0, false);
            }
            c.setIsOn(false);
            c.setLastUpdated(LocalDateTime.now());
            circuitRepo.save(c);
        }
        return active.size();
    }

    public Double getTotalActivePowerKw() {
        Double v = circuitRepo.sumActivePowerConsumption();
        return v != null ? v : 0.0;
    }

    public Long countActiveCircuits() {
        return circuitRepo.countActiveCircuits();
    }

    private LightingCircuitDTO toDTO(LightingCircuit c) {
        return LightingCircuitDTO.builder()
            .id(c.getId()).circuitCode(c.getCircuitCode()).name(c.getName())
            .floor(c.getFloor()).zone(c.getZone()).lightType(c.getLightType())
            .isOn(c.getIsOn()).dimmerLevel(c.getDimmerLevel())
            .powerConsumptionKw(c.getPowerConsumptionKw()).luxLevel(c.getLuxLevel())
            .motionDetected(c.getMotionDetected()).autoMode(c.getAutoMode())
            .lastUpdated(c.getLastUpdated())
            .build();
    }
}
