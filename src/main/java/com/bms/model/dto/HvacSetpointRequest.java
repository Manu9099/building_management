package com.bms.model.dto;
import lombok.*;
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class HvacSetpointRequest {
    private Long zoneId;
    private Double temperature;
    private String mode;
    private Integer fanSpeed;
    private Boolean autoMode;
}
