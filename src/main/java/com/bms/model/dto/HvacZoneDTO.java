package com.bms.model.dto;
import lombok.*;
import java.time.LocalDateTime;
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class HvacZoneDTO {
    private Long id;
    private String zoneCode;
    private String name;
    private String floor;
    private Double currentTemperature;
    private Double setpointTemperature;
    private Double currentHumidity;
    private Integer fanSpeedLevel;
    private Integer co2Ppm;
    private String mode;
    private String status;
    private Boolean autoMode;
    private Double energyConsumptionKw;
    private LocalDateTime lastUpdated;
}
