package com.bms.model.dto;
import lombok.*;
import java.time.LocalDateTime;
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class AlertDTO {
    private Long id;
    private String title;
    private String description;
    private String severity;
    private String category;
    private String sourceSystem;
    private String floor;
    private Boolean acknowledged;
    private Boolean resolved;
    private LocalDateTime createdAt;
    private LocalDateTime acknowledgedAt;
}
