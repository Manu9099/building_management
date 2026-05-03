# 🏢 BMS — Building Management System
## Sistema de Gestión y Control de Edificios Corporativos

---

## 📐 Arquitectura del Proyecto

```
bms-system/
├── pom.xml                                     ← Maven, todas las dependencias
├── src/main/java/com/bms/
│   ├── BMSApplication.java                     ← Entry point Spring Boot
│   ├── config/                                 ← Configuraciones generales
│   ├── controller/
│   │   └── Controllers.java                    ← REST + Thymeleaf controllers
│   ├── service/
│   │   ├── HvacService.java                    ← Lógica HVAC + BACnet
│   │   └── Services.java                       ← Energy, Lighting, Security, Alert
│   ├── repository/
│   │   └── Repositories.java                   ← JPA Repositories (todas las entidades)
│   ├── model/
│   │   ├── entity/
│   │   │   ├── HvacZone.java                   ← Entidad zona HVAC
│   │   │   └── Entities.java                   ← Resto de entidades JPA
│   │   ├── dto/
│   │   │   └── DTOs.java                       ← Todos los Data Transfer Objects
│   │   └── enums/
│   │       └── Enums.java                      ← Enumeraciones del dominio
│   ├── protocol/
│   │   ├── bacnet/
│   │   │   └── BacnetDriver.java               ← Driver BACnet/IP (BACnet4J)
│   │   └── modbus/
│   │       └── ModbusDriver.java               ← Driver Modbus TCP (Jamod)
│   ├── websocket/
│   │   └── WebSocket.java                      ← Config + Service + Controller WS
│   ├── scheduler/
│   │   └── BmsScheduler.java                   ← Polling de sensores y reportes
│   └── security/
│       └── SecurityConfig.java                 ← JWT + Spring Security
├── src/main/resources/
│   ├── application.properties                  ← Configuración completa
│   └── db/migration/
│       └── V1__Initial_Schema.sql              ← Schema PostgreSQL + datos iniciales
└── src/test/
    └── HvacServiceTest.java                    ← Tests unitarios e integración
```

---

## 🔧 Stack Tecnológico

| Capa | Tecnología |
|------|-----------|
| Framework | Spring Boot 3.2 |
| Base de Datos | PostgreSQL 15 |
| Series Temporales | InfluxDB 2.x |
| ORM | Spring Data JPA / Hibernate |
| Migraciones | Flyway |
| Protocolo HVAC | BACnet/IP (BACnet4J 6.0) |
| Protocolo Medidores | Modbus TCP (Jamod 1.2) |
| IoT Sensores | MQTT (Eclipse Paho) |
| UI | Spring MVC + Thymeleaf |
| Tiempo Real | WebSockets (STOMP) |
| Seguridad | Spring Security + JWT |
| Java | Java 17 |

---

## 🚀 Inicio Rápido

### 1. Requisitos
- Java 17+
- PostgreSQL 15
- (Opcional) InfluxDB 2.x para series temporales

### 2. Base de Datos
```sql
CREATE DATABASE bms_db;
CREATE USER bms_user WITH PASSWORD 'bms_secret';
GRANT ALL PRIVILEGES ON DATABASE bms_db TO bms_user;
```

### 3. Configurar application.properties
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/bms_db
spring.datasource.username=bms_user
spring.datasource.password=bms_secret
```

### 4. Compilar y ejecutar
```bash
mvn clean install -DskipTests
mvn spring-boot:run
```

### 5. Acceder al dashboard
```
http://localhost:8080/bms/
Usuario: admin
Password: Admin2024!
```

---

## 📡 Protocolos Industriales

### BACnet/IP
```
Dispositivos soportados: Chillers, AHUs, FCUs, VAVs
Función Code utilizado: ReadProperty, WriteProperty
Puerto estándar: UDP 47808
Configurar en: bacnet.broadcast-address y bacnet.port
```

### Modbus TCP
```
Dispositivos soportados: Medidores Schneider, ABB, Siemens
Función Codes: FC01, FC03, FC04, FC05, FC06
Puerto estándar: TCP 502
Registros de medidores: basado en perfil PM5000
```

---

## 🌐 API REST Endpoints

### HVAC
```
GET  /api/hvac/zones              → Todas las zonas
GET  /api/hvac/zones/floor/{f}    → Zonas por piso
POST /api/hvac/zones/setpoint     → Cambiar setpoint
GET  /api/hvac/equipment          → Equipos HVAC
POST /api/hvac/equipment/{id}/power → ON/OFF equipo
```

### Energía
```
GET /api/energy/meters            → Todos los medidores
GET /api/energy/dashboard         → Resumen energético
```

### Iluminación
```
GET  /api/lighting/circuits       → Circuitos
POST /api/lighting/command        → Encender/apagar/dimmer
POST /api/lighting/all-off        → Apagado total
```

### Seguridad
```
GET  /api/security/access-logs    → Registro de accesos
GET  /api/security/doors          → Estado de puertas
POST /api/security/doors/{code}/unlock → Desbloquear puerta
```

### Alertas
```
GET  /api/alerts                  → Alertas activas
POST /api/alerts/{id}/acknowledge → Reconocer alerta
POST /api/alerts/{id}/resolve     → Resolver alerta
```

---

## 🔌 WebSocket (Tiempo Real)

El cliente puede suscribirse a los siguientes topics STOMP:

```javascript
// En el frontend (Thymeleaf)
const socket = new SockJS('/bms/ws');
const stomp = Stomp.over(socket);

stomp.connect({}, () => {
    stomp.subscribe('/topic/hvac',      msg => updateHvacUI(JSON.parse(msg.body)));
    stomp.subscribe('/topic/energy',    msg => updateEnergyUI(JSON.parse(msg.body)));
    stomp.subscribe('/topic/alerts',    msg => showAlert(JSON.parse(msg.body)));
    stomp.subscribe('/topic/access',    msg => updateAccessLog(JSON.parse(msg.body)));
    stomp.subscribe('/topic/dashboard', msg => updateKPIs(JSON.parse(msg.body)));
});
```

---

## 🔐 Roles y Permisos

| Rol | Acceso |
|-----|--------|
| ADMIN | Todo — configuración, comandos, reportes |
| OPERATOR | Monitoreo + comandos HVAC e iluminación |
| SECURITY | Monitoreo + control de accesos |
| VIEWER | Solo lectura del dashboard |

---

## 📊 Schedulers Configurados

| Tarea | Frecuencia |
|-------|-----------|
| Polling sensores HVAC | Cada 5 seg |
| Polling medidores energía | Cada 60 seg |
| Push KPIs al dashboard | Cada 10 seg |
| Verificación mantenimiento | Cada hora |
| Reporte diario | Lun-Vie 6:00 AM |
| Limpieza históricos | Dom 2:00 AM |

---

## ✅ Tests
```bash
mvn test
```
Incluye: HvacServiceTest (unitarios) + BmsApplicationTest (integración)
