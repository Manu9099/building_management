package com.bms.service;

import com.bms.model.dto.AlertDTO;
import com.bms.model.entity.SystemAlert;
import com.bms.model.enums.AlertCategory;
import com.bms.model.enums.AlertSeverity;
import com.bms.repository.SystemAlertRepository;
import com.bms.websocket.BmsWebSocketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AlertService {

    private final SystemAlertRepository alertRepo;
    private final BmsWebSocketService   wsService;
    private final JavaMailSender        mailSender;

    @Value("${bms.alert.email.to:facilities@empresa.com}")
    private String alertEmailTo;

    @Transactional
    public SystemAlert createAlert(String title, String description,
                                    AlertSeverity severity, AlertCategory category,
                                    String sourceId, String floor) {
        // Evitar duplicados en últimos 10 minutos
        boolean exists = alertRepo.findActiveByCategoryDesc(category.name())
            .stream()
            .anyMatch(a -> sourceId != null
                && sourceId.equals(a.getSourceId())
                && a.getCreatedAt().isAfter(LocalDateTime.now().minusMinutes(10)));

        if (exists) return null;

        SystemAlert alert = SystemAlert.builder()
            .title(title)
            .description(description)
            .severity(severity)
            .category(category)
            .sourceId(sourceId)
            .floor(floor)
            .build();

        alertRepo.save(alert);
        wsService.sendAlert(toDTO(alert));

        if (severity == AlertSeverity.CRITICAL) {
            sendAlertEmail(alert);
        }

        log.warn("[Alert] {} | {} | {}", severity, category, title);
        return alert;
    }

    @Transactional
    public void acknowledgeAlert(Long alertId, String operator) {
        alertRepo.findById(alertId).ifPresent(a -> {
            a.setAcknowledged(true);
            a.setAcknowledgedBy(operator);
            a.setAcknowledgedAt(LocalDateTime.now());
            alertRepo.save(a);
        });
    }

    @Transactional
    public void resolveAlert(Long alertId) {
        alertRepo.findById(alertId).ifPresent(a -> {
            a.setResolved(true);
            a.setResolvedAt(LocalDateTime.now());
            alertRepo.save(a);
        });
    }

    public List<AlertDTO> getActiveAlerts() {
        return alertRepo.findByResolvedFalseOrderByCreatedAtDesc()
            .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public Long countActiveAlerts()   { return alertRepo.countActiveAlerts(); }
    public Long countCriticalAlerts() { return alertRepo.countCriticalAlerts(); }

    private void sendAlertEmail(SystemAlert alert) {
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(alertEmailTo.split(","));
            msg.setSubject("[BMS CRÍTICO] " + alert.getTitle());
            msg.setText(String.format(
                "ALERTA CRÍTICA — BMS\n\nTítulo: %s\nDetalle: %s\nPiso: %s\nFecha: %s",
                alert.getTitle(), alert.getDescription(),
                alert.getFloor(), alert.getCreatedAt()));
            mailSender.send(msg);
        } catch (Exception e) {
            log.error("[Alert] Error email: {}", e.getMessage());
        }
    }

    public AlertDTO toDTO(SystemAlert a) {
        return AlertDTO.builder()
            .id(a.getId()).title(a.getTitle()).description(a.getDescription())
            .severity(a.getSeverity() != null ? a.getSeverity().name() : null)
            .category(a.getCategory() != null ? a.getCategory().name() : null)
            .floor(a.getFloor())
            .acknowledged(a.getAcknowledged()).resolved(a.getResolved())
            .createdAt(a.getCreatedAt()).acknowledgedAt(a.getAcknowledgedAt())
            .build();
    }
}
