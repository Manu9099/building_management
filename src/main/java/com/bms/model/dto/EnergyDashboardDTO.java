package com.bms.model.dto;
import lombok.*;
import java.util.List;
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class EnergyDashboardDTO {
    private Double totalConsumptionKw;
    private Double solarGenerationKw;
    private Double netConsumptionKw;
    private Double dailyKwh;
    private Double estimatedCostToday;
    private Double savingsPercentage;
    private Double powerFactor;
    private String efficiencyRating;
    private List<EnergyBreakdownDTO> breakdown;
}
