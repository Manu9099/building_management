package com.bms.model.entity;

import com.bms.model.enums.EquipmentStatus;
import com.bms.model.enums.EquipmentType;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "hvac_equipment")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HvacEquipment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "equipment_code", nullable = false, unique = true, length = 30)
    private String equipmentCode;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "type")
    private EquipmentType type;

    @Column(name = "floor")
    private String floor;

    @Column(name = "zone_served", length = 100)
    private String zoneServed;

    @Column(name = "capacity_kw")
    private Double capacityKw;

    @Column(name = "load_percentage")
    private Double loadPercentage;

    @Column(name = "cop")
    private Double cop;

    @Column(name = "power_consumption_kw")
    private Double powerConsumptionKw;

    @Column(name = "running")
    private Boolean running;

    @Enumerated(EnumType.STRING)
    @Column(name = "equipment_status")
    private EquipmentStatus equipmentStatus;

    @Column(name = "bacnet_device_id")
    private Integer bacnetDeviceId;

    @Column(name = "last_maintenance")
    private LocalDateTime lastMaintenance;

    @Column(name = "next_maintenance")
    private LocalDateTime nextMaintenance;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;
}
