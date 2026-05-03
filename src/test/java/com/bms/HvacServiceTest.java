package com.bms;

import com.bms.model.entity.HvacZone;
import com.bms.model.enums.*;
import com.bms.protocol.bacnet.BacnetDriver;
import com.bms.repository.*;
import com.bms.service.HvacService;
import com.bms.websocket.BmsWebSocketService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HvacServiceTest {

    @Mock HvacZoneRepository      zoneRepo;
    @Mock HvacEquipmentRepository equipRepo;
    @Mock BacnetDriver            bacnetDriver;
    @Mock AlertService            alertService;
    @Mock BmsWebSocketService     wsService;

    @InjectMocks
    HvacService hvacService;

    private HvacZone sampleZone;

    @BeforeEach
    void setUp() {
        sampleZone = HvacZone.builder()
            .id(1L)
            .zoneCode("ZONE-TEST-01")
            .name("Zona Test")
            .floor("Piso 1")
            .setpointTemperature(22.0)
            .currentTemperature(21.5)
            .currentHumidity(50.0)
            .mode(HvacMode.COOLING)
            .status(ZoneStatus.OK)
            .autoMode(true)
            .bacnetDeviceId(1001)
            .bacnetObjectInstance(0)
            .build();
    }

    @Test
    @DisplayName("Poll zona HVAC — actualiza temperatura desde BACnet")
    void pollZone_shouldUpdateTemperature() {
        when(bacnetDriver.readAnalogValue(1001, 0)).thenReturn(Optional.of(23.5));
        when(bacnetDriver.readAnalogValue(1001, 1)).thenReturn(Optional.of(48.0));
        when(bacnetDriver.readAnalogValue(1001, 2)).thenReturn(Optional.of(600.0));
        when(zoneRepo.save(any())).thenReturn(sampleZone);

        hvacService.pollAndUpdateZone(sampleZone);

        assertEquals(23.5, sampleZone.getCurrentTemperature());
        assertEquals(48.0, sampleZone.getCurrentHumidity());
        assertEquals(600, sampleZone.getCo2Ppm());
        verify(zoneRepo, times(1)).save(sampleZone);
        verify(wsService, times(1)).sendHvacUpdate(any());
    }

    @Test
    @DisplayName("Temperatura crítica genera alerta CRITICAL")
    void pollZone_criticalTemperature_shouldCreateCriticalAlert() {
        when(bacnetDriver.readAnalogValue(1001, 0)).thenReturn(Optional.of(29.5));
        when(bacnetDriver.readAnalogValue(1001, 1)).thenReturn(Optional.empty());
        when(bacnetDriver.readAnalogValue(1001, 2)).thenReturn(Optional.empty());
        when(zoneRepo.save(any())).thenReturn(sampleZone);

        hvacService.pollAndUpdateZone(sampleZone);

        assertEquals(ZoneStatus.CRITICAL, sampleZone.getStatus());
        verify(alertService).createAlert(
            contains("Temperatura Crítica"),
            anyString(),
            eq(AlertSeverity.CRITICAL),
            eq(AlertCategory.HVAC),
            anyString(),
            anyString()
        );
    }

    @Test
    @DisplayName("Temperatura WARNING entre 26-28°C")
    void pollZone_warningTemperature() {
        when(bacnetDriver.readAnalogValue(1001, 0)).thenReturn(Optional.of(27.0));
        when(bacnetDriver.readAnalogValue(1001, 1)).thenReturn(Optional.empty());
        when(bacnetDriver.readAnalogValue(1001, 2)).thenReturn(Optional.empty());
        when(zoneRepo.save(any())).thenReturn(sampleZone);

        hvacService.pollAndUpdateZone(sampleZone);

        assertEquals(ZoneStatus.WARNING, sampleZone.getStatus());
    }

    @Test
    @DisplayName("BACnet no disponible — no falla el sistema")
    void pollZone_bacnetUnavailable_shouldNotCrash() {
        when(bacnetDriver.readAnalogValue(anyInt(), anyInt())).thenReturn(Optional.empty());
        when(zoneRepo.save(any())).thenReturn(sampleZone);

        assertDoesNotThrow(() -> hvacService.pollAndUpdateZone(sampleZone));
    }

    @Test
    @DisplayName("Setpoint temperatura escribe en BACnet")
    void setSetpoint_shouldWriteToBacnet() {
        HvacSetpointRequest req = HvacSetpointRequest.builder()
            .zoneId(1L)
            .temperature(21.0)
            .mode("COOLING")
            .build();

        when(zoneRepo.findById(1L)).thenReturn(Optional.of(sampleZone));
        when(bacnetDriver.writeAnalogValue(1001, 0, 21.0, 8)).thenReturn(true);
        when(zoneRepo.save(any())).thenReturn(sampleZone);

        boolean result = hvacService.setTemperatureSetpoint(req);

        assertTrue(result);
        assertEquals(21.0, sampleZone.getSetpointTemperature());
        verify(bacnetDriver).writeAnalogValue(1001, 0, 21.0, 8);
    }

    @Test
    @DisplayName("Zona no encontrada lanza excepción")
    void setSetpoint_zoneNotFound_throwsException() {
        HvacSetpointRequest req = HvacSetpointRequest.builder().zoneId(999L).build();
        when(zoneRepo.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> hvacService.setTemperatureSetpoint(req));
    }
}

// ============================================================
// INTEGRATION TEST
// ============================================================
@SpringBootTest
@ActiveProfiles("test")
class BmsApplicationTest {

    @Test
    @DisplayName("El contexto de Spring carga correctamente")
    void contextLoads() {
        // Si llega aquí, el contexto se cargó sin errores
        assertTrue(true);
    }
}
