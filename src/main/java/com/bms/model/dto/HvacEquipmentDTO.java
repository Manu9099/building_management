package com.bms.model.dto;
import lombok.*;
import java.time.LocalDateTime;
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class HvacEquipmentDTO {
    private Long id;
    private String equipmentCode;
    private String name;
    private String type;
    private String floor;
    private Double loadPercentage;
    private Double cop;
    private Double powerConsumptionKw;
    private String equipmentStatus;
    private LocalDateTime lastMaintenance;
    private LocalDateTime nextMaintenance;
}
