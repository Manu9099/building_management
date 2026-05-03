package com.bms.model.entity;

import com.bms.model.enums.HvacMode;
import com.bms.model.enums.ZoneStatus;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "hvac_zones")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class HvacZone {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "zone_code", nullable = false, unique = true, length = 20)
    private String zoneCode;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "floor")
    private String floor;

    @Column(name = "area_sqm")
    private Double areaSqm;

    @Column(name = "current_temperature")
    private Double currentTemperature;

    @Column(name = "setpoint_temperature")
    private Double setpointTemperature;

    @Column(name = "current_humidity")
    private Double currentHumidity;

    @Column(name = "co2_ppm")
    private Integer co2Ppm;

    @Column(name = "fan_speed_level")
    private Integer fanSpeedLevel;

    @Column(name = "occupied")
    private Boolean occupied;

    @Column(name = "auto_mode")
    private Boolean autoMode;

    @Enumerated(EnumType.STRING)
    @Column(name = "mode")
    private HvacMode mode;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private ZoneStatus status;

    @Column(name = "energy_consumption_kw")
    private Double energyConsumptionKw;

    @Column(name = "bacnet_device_id")
    private Integer bacnetDeviceId;

    @Column(name = "bacnet_object_instance")
    private Integer bacnetObjectInstance;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() { createdAt = LocalDateTime.now(); }
}
