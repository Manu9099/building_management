package com.bms.model.dto;
import lombok.*;
import java.time.LocalDateTime;
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class EnergyMeterDTO {
    private Long id;
    private String meterCode;
    private String name;
    private String circuit;
    private String floor;
    private Double voltageAvg;
    private Double currentTotal;
    private Double activePowerKw;
    private Double powerFactor;
    private Double frequencyHz;
    private Double totalEnergyKwh;
    private String status;
    private LocalDateTime lastUpdated;
}
