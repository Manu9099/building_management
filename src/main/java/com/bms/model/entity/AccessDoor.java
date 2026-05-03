package com.bms.model.entity;

import com.bms.model.enums.DoorStatus;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "access_doors")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class AccessDoor {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "door_code", nullable = false, unique = true, length = 30)
    private String doorCode;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "floor")
    private String floor;

    @Column(name = "zone")
    private String zone;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private DoorStatus status;

    @Column(name = "is_open")
    private Boolean isOpen;

    @Column(name = "locked")
    private Boolean locked;

    @Column(name = "alarm_active")
    private Boolean alarmActive;

    @Column(name = "access_level")
    private Integer accessLevel;

    @Column(name = "last_access")
    private LocalDateTime lastAccess;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;
}
