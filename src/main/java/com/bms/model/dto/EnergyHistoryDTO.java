package com.bms.model.dto;
import lombok.*;
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class EnergyHistoryDTO {
    private String hour;
    private Double consumptionKwh;
    private Double solarKwh;
}
