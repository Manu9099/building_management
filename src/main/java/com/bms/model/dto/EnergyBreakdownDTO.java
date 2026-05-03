package com.bms.model.dto;
import lombok.*;
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class EnergyBreakdownDTO {
    private String system;
    private Double powerKw;
    private Double percentage;
    private String color;
}
