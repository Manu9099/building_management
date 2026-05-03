package com.bms.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "lighting_circuits")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class LightingCircuit {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "circuit_code", nullable = false, unique = true, length = 30)
    private String circuitCode;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "floor")
    private String floor;

    @Column(name = "zone")
    private String zone;

    @Column(name = "light_type", length = 50)
    private String lightType;

    @Column(name = "is_on")
    private Boolean isOn;

    @Column(name = "dimmer_level")
    private Integer dimmerLevel;

    @Column(name = "lux_level")
    private Integer luxLevel;

    @Column(name = "motion_detected")
    private Boolean motionDetected;

    @Column(name = "auto_mode")
    private Boolean autoMode;

    @Column(name = "power_consumption_kw")
    private Double powerConsumptionKw;

    @Column(name = "scheduled")
    private Boolean scheduled;

    @Column(name = "modbus_host", length = 50)
    private String modbusHost;

    @Column(name = "modbus_port")
    private Integer modbusPort;

    @Column(name = "modbus_register_address")
    private Integer modbusRegisterAddress;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() { createdAt = LocalDateTime.now(); }
}
