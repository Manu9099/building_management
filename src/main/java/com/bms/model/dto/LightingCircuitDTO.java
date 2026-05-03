package com.bms.model.dto;
import lombok.*;
import java.time.LocalDateTime;
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class LightingCircuitDTO {
    private Long id;
    private String circuitCode;
    private String name;
    private String floor;
    private String zone;
    private String lightType;
    private Boolean isOn;
    private Integer dimmerLevel;
    private Double powerConsumptionKw;
    private Integer luxLevel;
    private Boolean motionDetected;
    private Boolean autoMode;
    private LocalDateTime lastUpdated;
}
