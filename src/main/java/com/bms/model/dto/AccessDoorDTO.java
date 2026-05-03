package com.bms.model.dto;
import lombok.*;
import java.time.LocalDateTime;
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class AccessDoorDTO {
    private Long id;
    private String doorCode;
    private String name;
    private String floor;
    private String status;
    private Boolean isOpen;
    private Boolean alarmActive;
    private Integer accessLevel;
    private LocalDateTime lastUpdated;
}
