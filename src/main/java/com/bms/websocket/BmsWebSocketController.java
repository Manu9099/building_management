package com.bms.websocket;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.*;
import org.springframework.stereotype.Controller;
@Slf4j
@Controller
@RequiredArgsConstructor
public class BmsWebSocketController {
    @MessageMapping("/subscribe.dashboard")
    public void handleDashboardSubscription(@Header("simpSessionId") String sessionId) {
        log.info("[WS] Nueva suscripción: session={}", sessionId);
    }
    @MessageMapping("/command.hvac")
    public void handleHvacCommand(String payload) {
        log.info("[WS] Comando HVAC: {}", payload);
    }
}
