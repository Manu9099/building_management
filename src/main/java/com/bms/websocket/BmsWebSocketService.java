package com.bms.websocket;

import com.bms.model.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class BmsWebSocketService {

    private final SimpMessagingTemplate messaging;

    public void sendHvacUpdate(HvacZoneDTO zone) {
        messaging.convertAndSend("/topic/hvac", buildMessage("HVAC_UPDATE", zone));
    }

    public void sendEnergyUpdate(EnergyMeterDTO meter) {
        messaging.convertAndSend("/topic/energy", buildMessage("ENERGY_UPDATE", meter));
    }

    public void sendAlert(AlertDTO alert) {
        messaging.convertAndSend("/topic/alerts", buildMessage("ALERT", alert));
        log.debug("[WS] Alert enviada: {}", alert.getTitle());
    }

    public void sendAccessEvent(AccessLogDTO access) {
        messaging.convertAndSend("/topic/access", buildMessage("ACCESS_EVENT", access));
    }

    public void sendLightingUpdate(LightingCircuitDTO circuit) {
        messaging.convertAndSend("/topic/lighting", buildMessage("LIGHTING_UPDATE", circuit));
    }

    public void sendDashboardSummary(DashboardSummaryDTO summary) {
        messaging.convertAndSend("/topic/dashboard", summary);
    }

    private WsMessageDTO buildMessage(String type, Object payload) {
        return WsMessageDTO.builder()
            .type(type)
            .payload(payload)
            .timestamp(LocalDateTime.now())
            .build();
    }
}
