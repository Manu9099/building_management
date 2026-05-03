package com.bms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * ============================================================
 * BMS - Building Management System
 * Sistema de Gestión y Control de Edificios Corporativos
 * ============================================================
 * Módulos:
 *   - HVAC / Climatización (BACnet4J)
 *   - Iluminación Inteligente (DALI / Modbus)
 *   - Seguridad y Control de Accesos
 *   - Energía y Medidores (Modbus TCP)
 *   - Alertas en Tiempo Real (WebSocket)
 *   - Dashboard Web (Spring Boot + Thymeleaf)
 * ============================================================
 */
@SpringBootApplication
@EnableScheduling
@EnableCaching
public class BMSApplication {

    public static void main(String[] args) {
        SpringApplication.run(BMSApplication.class, args);
    }
}
