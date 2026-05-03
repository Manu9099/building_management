package com.bms.service;

import com.bms.model.dto.*;
import com.bms.model.entity.*;
import com.bms.model.enums.*;
import com.bms.repository.*;
import com.bms.websocket.BmsWebSocketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SecurityService {

    private final AccessDoorRepository doorRepo;
    private final AccessLogRepository  logRepo;
    private final AlertService         alertService;
    private final BmsWebSocketService  wsService;

    public List<AccessLogDTO> getRecentAccessLogs(int limit) {
        return logRepo.findAllByOrderByTimestampDesc(PageRequest.of(0, limit))
            .stream().map(this::toLogDTO).collect(Collectors.toList());
    }

    public List<AccessDoorDTO> getAllDoors() {
        return doorRepo.findAll().stream().map(this::toDoorDTO).collect(Collectors.toList());
    }

    @Transactional
    public AccessLog registerAccess(String doorCode, String personName,
                                     String cardNumber, String method,
                                     AccessResult result, String deniedReason) {
        AccessDoor door = doorRepo.findByDoorCode(doorCode).orElse(null);

        AccessLog entry = AccessLog.builder()
            .door(door).personName(personName).cardNumber(cardNumber)
            .accessMethod(method).result(result).deniedReason(deniedReason)
            .build();
        logRepo.save(entry);

        if (result == AccessResult.DENIED && cardNumber != null) {
            long denials = logRepo.countDeniedAttempts(
                cardNumber, LocalDateTime.now().minusMinutes(15));
            if (denials >= 3) {
                alertService.createAlert(
                    "Acceso Denegado Reiterado — " + (door != null ? door.getName() : doorCode),
                    String.format("Tarjeta %s: %d intentos fallidos. Razón: %s",
                        cardNumber, denials, deniedReason),
                    AlertSeverity.WARNING, AlertCategory.SECURITY,
                    doorCode, door != null ? door.getFloor() : null
                );
            }
        }

        wsService.sendAccessEvent(toLogDTO(entry));
        return entry;
    }

    @Transactional
    public boolean unlockDoor(String doorCode, String operatorName) {
        AccessDoor door = doorRepo.findByDoorCode(doorCode)
            .orElseThrow(() -> new RuntimeException("Puerta no encontrada: " + doorCode));
        door.setStatus(DoorStatus.UNLOCKED);
        door.setLastUpdated(LocalDateTime.now());
        doorRepo.save(door);
        log.info("[Security] Puerta '{}' desbloqueada por {}", doorCode, operatorName);
        return true;
    }

    public Long countLockedDoors() { return doorRepo.countLockedDoors(); }

    private AccessLogDTO toLogDTO(AccessLog l) {
        return AccessLogDTO.builder()
            .id(l.getId())
            .doorCode(l.getDoor() != null ? l.getDoor().getDoorCode() : "N/A")
            .doorName(l.getDoor() != null ? l.getDoor().getName() : "N/A")
            .floor(l.getDoor() != null ? l.getDoor().getFloor() : null)
            .personName(l.getPersonName()).cardNumber(l.getCardNumber())
            .accessMethod(l.getAccessMethod())
            .result(l.getResult() != null ? l.getResult().name() : null)
            .deniedReason(l.getDeniedReason()).timestamp(l.getTimestamp())
            .build();
    }

    private AccessDoorDTO toDoorDTO(AccessDoor d) {
        return AccessDoorDTO.builder()
            .id(d.getId()).doorCode(d.getDoorCode()).name(d.getName())
            .floor(d.getFloor())
            .status(d.getStatus() != null ? d.getStatus().name() : null)
            .isOpen(d.getIsOpen()).alarmActive(d.getAlarmActive())
            .accessLevel(d.getAccessLevel()).lastUpdated(d.getLastUpdated())
            .build();
    }
}
