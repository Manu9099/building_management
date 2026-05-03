package com.bms.model.dto;
import lombok.*;
import java.time.LocalDateTime;
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class DashboardSummaryDTO {
    private Double avgTemperature;
    private Double totalEnergyKw;
    private Double solarEnergyKw;
    private Long activeAlerts;
    private Long criticalAlerts;
    private Integer occupancy;
    private Integer maxOccupancy;
    private Double occupancyPercent;
    private Long hvacZonesOnline;
    private Long lightCircuitsOn;
    private Long doorsLocked;
    private String buildingStatus;
    private LocalDateTime lastUpdated;
}
