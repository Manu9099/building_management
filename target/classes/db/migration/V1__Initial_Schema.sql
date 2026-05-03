-- ============================================================
-- BMS - Building Management System
-- V1 - Schema inicial alineado con entidades JPA
-- ============================================================

CREATE TABLE hvac_zones (
    id                      BIGSERIAL PRIMARY KEY,
    zone_code               VARCHAR(20)  NOT NULL UNIQUE,
    name                    VARCHAR(100) NOT NULL,
    floor                   VARCHAR(50),
    area_sqm                DOUBLE PRECISION,
    current_temperature     DOUBLE PRECISION,
    setpoint_temperature    DOUBLE PRECISION,
    current_humidity        DOUBLE PRECISION,
    co2_ppm                 INTEGER,
    fan_speed_level         INTEGER,
    occupied                BOOLEAN      DEFAULT FALSE,
    auto_mode               BOOLEAN      DEFAULT TRUE,
    mode                    VARCHAR(20)  DEFAULT 'AUTO',
    status                  VARCHAR(20)  DEFAULT 'ONLINE',
    energy_consumption_kw   DOUBLE PRECISION,
    bacnet_device_id        INTEGER,
    bacnet_object_instance  INTEGER,
    last_updated            TIMESTAMP,
    created_at              TIMESTAMP    DEFAULT NOW()
);

CREATE TABLE hvac_equipment (
    id                  BIGSERIAL PRIMARY KEY,
    equipment_code      VARCHAR(30)  NOT NULL UNIQUE,
    name                VARCHAR(100) NOT NULL,
    type                VARCHAR(30),
    floor               VARCHAR(50),
    zone_served         VARCHAR(100),
    capacity_kw         DOUBLE PRECISION,
    load_percentage     DOUBLE PRECISION,
    cop                 DOUBLE PRECISION,
    power_consumption_kw DOUBLE PRECISION,
    running             BOOLEAN      DEFAULT FALSE,
    equipment_status    VARCHAR(20)  DEFAULT 'ON',
    bacnet_device_id    INTEGER,
    last_maintenance    TIMESTAMP,
    next_maintenance    TIMESTAMP,
    last_updated        TIMESTAMP
);

CREATE TABLE lighting_circuits (
    id                      BIGSERIAL PRIMARY KEY,
    circuit_code            VARCHAR(30)  NOT NULL UNIQUE,
    name                    VARCHAR(100) NOT NULL,
    floor                   VARCHAR(50),
    zone                    VARCHAR(50),
    light_type              VARCHAR(50),
    is_on                   BOOLEAN      DEFAULT FALSE,
    dimmer_level            INTEGER      DEFAULT 100,
    lux_level               INTEGER,
    motion_detected         BOOLEAN      DEFAULT FALSE,
    auto_mode               BOOLEAN      DEFAULT TRUE,
    power_consumption_kw    DOUBLE PRECISION,
    scheduled               BOOLEAN      DEFAULT FALSE,
    modbus_host             VARCHAR(50),
    modbus_port             INTEGER      DEFAULT 502,
    modbus_register_address INTEGER,
    last_updated            TIMESTAMP,
    created_at              TIMESTAMP    DEFAULT NOW()
);

CREATE TABLE energy_meters (
    id                  BIGSERIAL PRIMARY KEY,
    meter_code          VARCHAR(50)  NOT NULL UNIQUE,
    name                VARCHAR(100) NOT NULL,
    circuit             VARCHAR(50),
    floor               VARCHAR(50),
    voltage_l1          DOUBLE PRECISION,
    voltage_l2          DOUBLE PRECISION,
    voltage_l3          DOUBLE PRECISION,
    current_l1          DOUBLE PRECISION,
    current_l2          DOUBLE PRECISION,
    current_l3          DOUBLE PRECISION,
    active_power_kw     DOUBLE PRECISION,
    reactive_power_kvar DOUBLE PRECISION,
    apparent_power_kva  DOUBLE PRECISION,
    power_factor        DOUBLE PRECISION,
    frequency_hz        DOUBLE PRECISION,
    total_energy_kwh    DOUBLE PRECISION,
    modbus_host         VARCHAR(50),
    modbus_port         INTEGER DEFAULT 502,
    modbus_slave_id     INTEGER DEFAULT 1,
    status              VARCHAR(20) DEFAULT 'OFFLINE',
    last_updated        TIMESTAMP
);

CREATE TABLE energy_snapshots (
    id              BIGSERIAL PRIMARY KEY,
    meter_id        BIGINT REFERENCES energy_meters(id),
    active_power_kw DOUBLE PRECISION,
    total_energy_kwh DOUBLE PRECISION,
    power_factor    DOUBLE PRECISION,
    recorded_at     TIMESTAMP DEFAULT NOW()
);

CREATE TABLE access_doors (
    id              BIGSERIAL PRIMARY KEY,
    door_code       VARCHAR(30)  NOT NULL UNIQUE,
    name            VARCHAR(100) NOT NULL,
    floor           VARCHAR(50),
    zone            VARCHAR(50),
    status          VARCHAR(20)  DEFAULT 'LOCKED',
    is_open         BOOLEAN      DEFAULT FALSE,
    locked          BOOLEAN      DEFAULT TRUE,
    alarm_active    BOOLEAN      DEFAULT FALSE,
    access_level    INTEGER      DEFAULT 1,
    last_access     TIMESTAMP,
    last_updated    TIMESTAMP
);

CREATE TABLE access_logs (
    id              BIGSERIAL PRIMARY KEY,
    door_id         BIGINT REFERENCES access_doors(id),
    user_id         BIGINT,
    card_number     VARCHAR(50),
    person_name     VARCHAR(100),
    access_method   VARCHAR(30),
    result          VARCHAR(20)  NOT NULL,
    denied_reason   VARCHAR(200),
    timestamp       TIMESTAMP    DEFAULT NOW()
);

CREATE TABLE bms_users (
    id              BIGSERIAL PRIMARY KEY,
    username        VARCHAR(50)  NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    full_name       VARCHAR(100),
    email           VARCHAR(100),
    role            VARCHAR(20)  DEFAULT 'VIEWER',
    active          BOOLEAN      DEFAULT TRUE,
    last_login      TIMESTAMP,
    created_at      TIMESTAMP    DEFAULT NOW()
);

CREATE TABLE system_alerts (
    id               BIGSERIAL PRIMARY KEY,
    title            VARCHAR(200) NOT NULL,
    description      TEXT,
    message          VARCHAR(1000),
    severity         VARCHAR(20)  NOT NULL,
    source           VARCHAR(100),
    source_id        VARCHAR(100),
    floor            VARCHAR(50),
    category         VARCHAR(30),
    active           BOOLEAN      DEFAULT TRUE,
    acknowledged     BOOLEAN      DEFAULT FALSE,
    acknowledged_by  VARCHAR(50),
    acknowledged_at  TIMESTAMP,
    resolved         BOOLEAN      DEFAULT FALSE,
    resolved_at      TIMESTAMP,
    created_at       TIMESTAMP    DEFAULT NOW()
);

-- Índices
CREATE INDEX idx_hvac_zones_floor      ON hvac_zones(floor);
CREATE INDEX idx_hvac_zones_status     ON hvac_zones(status);
CREATE INDEX idx_hvac_equip_type       ON hvac_equipment(type);
CREATE INDEX idx_lighting_floor        ON lighting_circuits(floor);
CREATE INDEX idx_lighting_is_on        ON lighting_circuits(is_on);
CREATE INDEX idx_energy_meter_code     ON energy_meters(meter_code);
CREATE INDEX idx_energy_snap_meter     ON energy_snapshots(meter_id);
CREATE INDEX idx_energy_snap_ts        ON energy_snapshots(recorded_at DESC);
CREATE INDEX idx_access_logs_door      ON access_logs(door_id);
CREATE INDEX idx_access_logs_ts        ON access_logs(timestamp DESC);
CREATE INDEX idx_alerts_active         ON system_alerts(active);
CREATE INDEX idx_alerts_severity       ON system_alerts(severity);

-- Usuario admin por defecto (password: Admin2024!)
INSERT INTO bms_users (username, password_hash, full_name, email, role, active)
VALUES ('admin', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'Administrador', 'admin@bms.com', 'ADMIN', TRUE);

-- Zonas HVAC
INSERT INTO hvac_zones (zone_code, name, floor, area_sqm, setpoint_temperature, mode, bacnet_device_id, bacnet_object_instance)
VALUES
    ('ZONE-LB-01', 'Lobby Principal',  'Piso 1', 120.0, 22.0, 'COOLING', 1001, 0),
    ('ZONE-OF-02', 'Oficinas Piso 2',  'Piso 2', 200.0, 22.0, 'COOLING', 1002, 0),
    ('ZONE-OF-03', 'Oficinas Piso 3',  'Piso 3', 200.0, 22.0, 'COOLING', 1003, 0),
    ('ZONE-SC-01', 'Sala Conf. A',     'Piso 2',  50.0, 21.0, 'AUTO',    1004, 0),
    ('ZONE-SC-02', 'Sala Conf. B',     'Piso 3',  50.0, 21.0, 'AUTO',    1005, 0),
    ('ZONE-SR-B1', 'Sala Servidores',  'Sótano',  30.0, 18.0, 'COOLING', 1006, 0),
    ('ZONE-GE-05', 'Gerencia',         'Piso 5',  80.0, 22.0, 'COOLING', 1007, 0),
    ('ZONE-CF-01', 'Cafetería',        'Piso 1',  90.0, 23.0, 'AUTO',    1008, 0);

-- Equipos HVAC
INSERT INTO hvac_equipment (equipment_code, name, type, floor, equipment_status, bacnet_device_id)
VALUES
    ('CHW-01', 'Chiller #1',        'CHILLER', 'Sótano', 'ON', 2001),
    ('CHW-02', 'Chiller #2',        'CHILLER', 'Sótano', 'ON', 2002),
    ('AHU-01', 'Manejadora AHU-01', 'AHU',     'Piso 1', 'ON', 2003),
    ('AHU-02', 'Manejadora AHU-02', 'AHU',     'Piso 3', 'ON', 2004),
    ('FCU-01', 'Fan Coil Lobby',    'FCU',     'Piso 1', 'ON', 2005),
    ('FCU-02', 'Fan Coil Oficinas', 'FCU',     'Piso 2', 'ON', 2006);

-- Medidores de energía
INSERT INTO energy_meters (meter_code, name, circuit, floor, modbus_host, modbus_port, modbus_slave_id, status)
VALUES
    ('MTR-MAIN', 'Medidor Principal',  'Main',   'Sótano', '192.168.1.100', 502, 1, 'ONLINE'),
    ('MTR-HVAC', 'Medidor HVAC',       'HVAC',   'Sótano', '192.168.1.101', 502, 2, 'ONLINE'),
    ('MTR-LIT',  'Medidor Iluminación','Lighting','Piso 1', '192.168.1.102', 502, 3, 'ONLINE'),
    ('MTR-OFF2', 'Medidor Oficinas 2', 'Office', 'Piso 2', '192.168.1.103', 502, 4, 'ONLINE');

-- Puertas de acceso
INSERT INTO access_doors (door_code, name, floor, zone, status, access_level)
VALUES
    ('DOOR-MAIN', 'Entrada Principal', 'Piso 1', 'Lobby',   'LOCKED', 1),
    ('DOOR-OFF2', 'Oficinas Piso 2',   'Piso 2', 'Oficinas','LOCKED', 2),
    ('DOOR-SRV',  'Sala Servidores',   'Sótano', 'Técnica', 'LOCKED', 3),
    ('DOOR-GER',  'Gerencia',          'Piso 5', 'Gerencia','LOCKED', 3);

-- Circuitos de iluminación
INSERT INTO lighting_circuits (circuit_code, name, floor, zone, light_type, is_on, dimmer_level, modbus_host)
VALUES
    ('LIT-LB-01', 'Lobby Principal',  'Piso 1', 'Lobby',    'LED', TRUE,  80, '192.168.1.110'),
    ('LIT-OF-21', 'Oficinas 2-Norte', 'Piso 2', 'Oficinas', 'LED', TRUE, 100, '192.168.1.111'),
    ('LIT-OF-22', 'Oficinas 2-Sur',   'Piso 2', 'Oficinas', 'LED', TRUE, 100, '192.168.1.111'),
    ('LIT-SC-01', 'Sala Conf. A',     'Piso 2', 'Salas',    'LED', FALSE,  0, '192.168.1.112'),
    ('LIT-SR-B1', 'Sala Servidores',  'Sótano', 'Técnica',  'LED', TRUE,  60, '192.168.1.113');
