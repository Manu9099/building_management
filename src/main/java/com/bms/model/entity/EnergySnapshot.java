package com.bms.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "energy_snapshots")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EnergySnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "meter_id")
    private EnergyMeter meter;

    @Column(name = "active_power_kw")
    private Double activePowerKw;

    @Column(name = "total_energy_kwh")
    private Double totalEnergyKwh;

    @Column(name = "power_factor")
    private Double powerFactor;

    @Column(name = "recorded_at")
    private LocalDateTime recordedAt;

    @PrePersist
    protected void onCreate() { recordedAt = LocalDateTime.now(); }
}
