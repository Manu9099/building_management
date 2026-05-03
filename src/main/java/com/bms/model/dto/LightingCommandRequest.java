package com.bms.model.dto;
import lombok.*;
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class LightingCommandRequest {
    private Long circuitId;
    private Boolean turnOn;
    private Integer dimmerLevel;
    private Boolean autoMode;
}
