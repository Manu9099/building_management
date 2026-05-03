package com.bms.service;

import com.bms.model.dto.*;
import com.bms.model.entity.*;
import com.bms.model.enums.*;
import com.bms.protocol.modbus.ModbusDriver;
import com.bms.repository.*;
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
public class EnergyService {

    private final EnergyMeterRepository    meterRepo;
    private final EnergySnapshotRepository snapshotRepo;
    private final ModbusDriver             modbusDriver;
    private final AlertService             alertService;
    private final BmsWebSocketService      wsService;

    @Transactional
    public void pollMeter(EnergyMeter meter) {
        if (meter.getModbusHost() == null) return;

        Optional<int[]> regs = modbusDriver.readInputRegisters(
            meter.getModbusHost(),
            meter.getModbusPort() != null ? meter.getModbusPort() : 502,
            meter.getModbusSlaveId() != null ? meter.getModbusSlaveId() : 1,
            3000, 18
        );

        if (regs.isPresent()) {
            int[] r = regs.get();
            meter.setVoltageL1(modbusDriver.registersToFloat(r[0],  r[1]));
            meter.setVoltageL2(modbusDriver.registersToFloat(r[2],  r[3]));
            meter.setVoltageL3(modbusDriver.registersToFloat(r[4],  r[5]));
            meter.setCurrentL1(modbusDriver.registersToFloat(r[6],  r[7]));
            meter.setCurrentL2(modbusDriver.registersToFloat(r[8],  r[9]));
            meter.setCurrentL3(modbusDriver.registersToFloat(r[10], r[11]));
            meter.setActivePowerKw(modbusDriver.registersToFloat(r[12], r[13]));
            meter.setPowerFactor(modbusDriver.registersToFloat(r[14], r[15]));
            meter.setFrequencyHz(modbusDriver.registersToFloat(r[16], r[17]));
            meter.setStatus(MeterStatus.ONLINE);
            meter.setLastUpdated(LocalDateTime.now());

            EnergySnapshot snap = EnergySnapshot.builder()
                .meter(meter)
                .activePowerKw(meter.getActivePowerKw())
                .totalEnergyKwh(meter.getTotalEnergyKwh())
                .powerFactor(meter.getPowerFactor())
                .build();
            snapshotRepo.save(snap);
            meterRepo.save(meter);

            if (meter.getPowerFactor() != null && meter.getPowerFactor() < 0.85) {
                alertService.createAlert(
                    "Factor de Potencia Bajo — " + meter.getName(),
                    String.format("FP: %.2f (mínimo 0.85)", meter.getPowerFactor()),
                    AlertSeverity.WARNING, AlertCategory.ENERGY,
                    meter.getMeterCode(), meter.getFloor()
                );
            }
            wsService.sendEnergyUpdate(toDTO(meter));
        } else {
            meter.setStatus(MeterStatus.OFFLINE);
            meterRepo.save(meter);
        }
    }

    public EnergyDashboardDTO getDashboardData() {
        List<EnergyMeter> meters = meterRepo.findAll();

        double total  = sumByCircuit(meters, "ACOMETIDA");
        double solar  = sumByCircuit(meters, "SOLAR");
        double hvac   = sumByCircuit(meters, "HVAC");
        double lights = sumByCircuit(meters, "ILUM");
        double ups    = sumByCircuit(meters, "UPS");
        double others = total - hvac - lights - ups;

        List<EnergyBreakdownDTO> breakdown = List.of(
            new EnergyBreakdownDTO("HVAC",         hvac,   total > 0 ? hvac/total*100   : 0, "#00d4ff"),
            new EnergyBreakdownDTO("Iluminación",  lights, total > 0 ? lights/total*100 : 0, "#ffd84a"),
            new EnergyBreakdownDTO("Servidores",   ups,    total > 0 ? ups/total*100    : 0, "#ff3355"),
            new EnergyBreakdownDTO("Otros",        others, total > 0 ? others/total*100 : 0, "#6a9ab8")
        );

        return EnergyDashboardDTO.builder()
            .totalConsumptionKw(round(total))
            .solarGenerationKw(round(solar))
            .netConsumptionKw(round(total - solar))
            .savingsPercentage(total > 0 ? round(solar / total * 100) : 0)
            .efficiencyRating("A+")
            .breakdown(breakdown)
            .build();
    }

    public List<EnergyMeterDTO> getAllMeters() {
        return meterRepo.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    private double sumByCircuit(List<EnergyMeter> meters, String circuit) {
        return meters.stream()
            .filter(m -> circuit.equals(m.getCircuit()))
            .mapToDouble(m -> m.getActivePowerKw() != null ? m.getActivePowerKw() : 0)
            .sum();
    }

    private double round(double val) { return Math.round(val * 10.0) / 10.0; }

    private EnergyMeterDTO toDTO(EnergyMeter m) {
        double vAvg = avg(m.getVoltageL1(), m.getVoltageL2(), m.getVoltageL3());
        return EnergyMeterDTO.builder()
            .id(m.getId()).meterCode(m.getMeterCode()).name(m.getName())
            .circuit(m.getCircuit()).floor(m.getFloor())
            .voltageAvg(round(vAvg))
            .activePowerKw(m.getActivePowerKw())
            .powerFactor(m.getPowerFactor())
            .frequencyHz(m.getFrequencyHz())
            .totalEnergyKwh(m.getTotalEnergyKwh())
            .status(m.getStatus() != null ? m.getStatus().name() : "UNKNOWN")
            .lastUpdated(m.getLastUpdated())
            .build();
    }

    private double avg(Double... vals) {
        double sum = 0; int count = 0;
        for (Double v : vals) { if (v != null) { sum += v; count++; } }
        return count > 0 ? sum / count : 0;
    }
}
