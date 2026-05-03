package com.bms.model.entity;

import com.bms.model.enums.MeterStatus;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "energy_meters")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EnergyMeter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "meter_code", nullable = false, unique = true, length = 50)
    private String meterCode;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "circuit")
    private String circuit;

    @Column(name = "floor")
    private String floor;

    @Column(name = "voltage_l1")
    private Double voltageL1;

    @Column(name = "voltage_l2")
    private Double voltageL2;

    @Column(name = "voltage_l3")
    private Double voltageL3;

    @Column(name = "current_l1")
    private Double currentL1;

    @Column(name = "current_l2")
    private Double currentL2;

    @Column(name = "current_l3")
    private Double currentL3;

    @Column(name = "active_power_kw")
    private Double activePowerKw;

    @Column(name = "reactive_power_kvar")
    private Double reactivePowerKvar;

    @Column(name = "apparent_power_kva")
    private Double apparentPowerKva;

    @Column(name = "power_factor")
    private Double powerFactor;

    @Column(name = "frequency_hz")
    private Double frequencyHz;

    @Column(name = "total_energy_kwh")
    private Double totalEnergyKwh;

    @Column(name = "modbus_host")
    private String modbusHost;

    @Column(name = "modbus_port")
    private Integer modbusPort;

    @Column(name = "modbus_slave_id")
    private Integer modbusSlaveId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private MeterStatus status;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;
}
