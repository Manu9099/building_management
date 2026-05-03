package com.bms.model.entity;

import com.bms.model.enums.AccessResult;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "access_logs")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class AccessLog {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "door_id")
    private AccessDoor door;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "card_number", length = 50)
    private String cardNumber;

    @Column(name = "person_name", length = 100)
    private String personName;

    @Column(name = "access_method", length = 30)
    private String accessMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "result")
    private AccessResult result;

    @Column(name = "denied_reason", length = 200)
    private String deniedReason;

    @Column(name = "timestamp")
    private LocalDateTime timestamp;

    @PrePersist
    protected void onCreate() { timestamp = LocalDateTime.now(); }
}
