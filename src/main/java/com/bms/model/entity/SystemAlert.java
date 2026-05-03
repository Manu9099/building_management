package com.bms.model.entity;

import com.bms.model.enums.AlertCategory;
import com.bms.model.enums.AlertSeverity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "system_alerts")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class SystemAlert {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "message", length = 1000)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity")
    private AlertSeverity severity;

    @Column(name = "source", length = 100)
    private String source;

    @Column(name = "source_id", length = 100)
    private String sourceId;

    @Column(name = "floor", length = 50)
    private String floor;

    @Enumerated(EnumType.STRING)
    @Column(name = "category")
    private AlertCategory category;

    @Column(name = "active")
    private Boolean active;

    @Column(name = "acknowledged")
    private Boolean acknowledged;

    @Column(name = "acknowledged_by", length = 50)
    private String acknowledgedBy;

    @Column(name = "acknowledged_at")
    private LocalDateTime acknowledgedAt;

    @Column(name = "resolved")
    private Boolean resolved;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() { createdAt = LocalDateTime.now(); }
}
