package com.bms.model.dto;
import lombok.*;
import java.time.LocalDateTime;
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class WsMessageDTO {
    private String type;
    private String topic;
    private Object payload;
    private LocalDateTime timestamp;
}
