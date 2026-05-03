package com.bms.model.dto;
import lombok.*;
import java.time.LocalDateTime;
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class AccessLogDTO {
    private Long id;
    private String doorCode;
    private String doorName;
    private String floor;
    private String personName;
    private String cardNumber;
    private String accessMethod;
    private String result;
    private String deniedReason;
    private LocalDateTime timestamp;
}
