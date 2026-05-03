package com.bms.protocol.modbus;

import com.ghgande.j2mod.modbus.io.ModbusTCPTransaction;
import com.ghgande.j2mod.modbus.msg.*;
import com.ghgande.j2mod.modbus.net.TCPMasterConnection;
import com.ghgande.j2mod.modbus.procimg.SimpleRegister;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.InetAddress;
import java.nio.ByteBuffer;
import java.util.Optional;

/**
 * Driver Modbus TCP usando j2mod — disponible en Maven Central.
 * j2mod es el fork activo de la librería jamod.
 *
 * Soporta:
 *   FC01 — Read Coils (bobinas digitales)
 *   FC03 — Read Holding Registers
 *   FC04 — Read Input Registers
 *   FC05 — Write Single Coil
 *   FC06 — Write Single Register
 *
 * Uso típico en BMS:
 *   - Medidores de energía (Schneider PM, ABB, Siemens SENTRON)
 *   - Controladores de iluminación DALI/Modbus
 *   - PLCs de control HVAC
 *
 * Puerto TCP estándar Modbus: 502
 */
@Slf4j
@Component
public class ModbusDriver {

    @Value("${modbus.timeout:3000}")
    private int timeoutMs;

    @Value("${modbus.retries:3}")
    private int retries;

    @Value("${modbus.enabled:true}")
    private boolean enabled;

    // ── Lectura FC03 — Holding Registers ─────────────────────

    /**
     * Lee registros Holding (FC03).
     * Uso: setpoints, configuraciones, valores de medidores.
     *
     * @param host     IP del dispositivo Modbus
     * @param port     Puerto TCP (por defecto 502)
     * @param unitId   Slave / Unit ID
     * @param register Dirección del primer registro (base 0)
     * @param count    Cantidad de registros a leer
     */
    public Optional<int[]> readHoldingRegisters(String host, int port,
                                                 int unitId, int register, int count) {
        if (!enabled) return Optional.empty();
        TCPMasterConnection conn = null;
        try {
            conn = connect(host, port);
            ReadMultipleRegistersRequest req = new ReadMultipleRegistersRequest(register, count);
            req.setUnitID(unitId);

            ModbusTCPTransaction tx = new ModbusTCPTransaction(conn);
            tx.setRequest(req);
            tx.setRetries(retries);
            tx.execute();

            ReadMultipleRegistersResponse resp = (ReadMultipleRegistersResponse) tx.getResponse();
            int[] values = new int[count];
            for (int i = 0; i < count; i++) {
                values[i] = resp.getRegisterValue(i);
            }
            return Optional.of(values);
        } catch (Exception e) {
            log.warn("[Modbus] readHolding {}:{} reg={} — {}", host, port, register, e.getMessage());
            return Optional.empty();
        } finally {
            disconnect(conn);
        }
    }

    // ── Lectura FC04 — Input Registers ───────────────────────

    /**
     * Lee registros de entrada (FC04).
     * Uso: valores de medición de solo lectura (voltaje, corriente, potencia).
     */
    public Optional<int[]> readInputRegisters(String host, int port,
                                               int unitId, int register, int count) {
        if (!enabled) return Optional.empty();
        TCPMasterConnection conn = null;
        try {
            conn = connect(host, port);
            ReadInputRegistersRequest req = new ReadInputRegistersRequest(register, count);
            req.setUnitID(unitId);

            ModbusTCPTransaction tx = new ModbusTCPTransaction(conn);
            tx.setRequest(req);
            tx.setRetries(retries);
            tx.execute();

            ReadInputRegistersResponse resp = (ReadInputRegistersResponse) tx.getResponse();
            int[] values = new int[count];
            for (int i = 0; i < count; i++) {
                values[i] = resp.getRegisterValue(i);
            }
            return Optional.of(values);
        } catch (Exception e) {
            log.warn("[Modbus] readInput {}:{} reg={} — {}", host, port, register, e.getMessage());
            return Optional.empty();
        } finally {
            disconnect(conn);
        }
    }

    // ── Lectura FC01 — Coils ──────────────────────────────────

    /**
     * Lee una bobina digital (FC01).
     * Uso: estado ON/OFF de circuitos de iluminación.
     */
    public Optional<Boolean> readCoil(String host, int port, int unitId, int coilAddress) {
        if (!enabled) return Optional.empty();
        TCPMasterConnection conn = null;
        try {
            conn = connect(host, port);
            ReadCoilsRequest req = new ReadCoilsRequest(coilAddress, 1);
            req.setUnitID(unitId);

            ModbusTCPTransaction tx = new ModbusTCPTransaction(conn);
            tx.setRequest(req);
            tx.execute();

            ReadCoilsResponse resp = (ReadCoilsResponse) tx.getResponse();
            return Optional.of(resp.getCoilStatus(0));
        } catch (Exception e) {
            log.warn("[Modbus] readCoil {}:{} addr={} — {}", host, port, coilAddress, e.getMessage());
            return Optional.empty();
        } finally {
            disconnect(conn);
        }
    }

    // ── Escritura FC06 — Single Register ─────────────────────

    /**
     * Escribe un registro Holding (FC06).
     * Uso: nivel de dimmer (0-100), parámetros de control.
     */
    public boolean writeSingleRegister(String host, int port,
                                        int unitId, int register, int value) {
        if (!enabled) return false;
        TCPMasterConnection conn = null;
        try {
            conn = connect(host, port);
            WriteSingleRegisterRequest req = new WriteSingleRegisterRequest(
                register, new SimpleRegister(value)
            );
            req.setUnitID(unitId);

            ModbusTCPTransaction tx = new ModbusTCPTransaction(conn);
            tx.setRequest(req);
            tx.execute();

            log.info("[Modbus] ✍️  WriteReg {}:{} reg={} val={}", host, port, register, value);
            return true;
        } catch (Exception e) {
            log.error("[Modbus] writeSingleRegister FAILED {}:{} — {}", host, port, e.getMessage());
            return false;
        } finally {
            disconnect(conn);
        }
    }

    // ── Escritura FC05 — Single Coil ─────────────────────────

    /**
     * Escribe una bobina digital (FC05).
     * Uso: encender/apagar circuito de iluminación.
     */
    public boolean writeCoil(String host, int port, int unitId, int coilAddress, boolean value) {
        if (!enabled) return false;
        TCPMasterConnection conn = null;
        try {
            conn = connect(host, port);
            WriteCoilRequest req = new WriteCoilRequest(coilAddress, value);
            req.setUnitID(unitId);

            ModbusTCPTransaction tx = new ModbusTCPTransaction(conn);
            tx.setRequest(req);
            tx.execute();

            log.info("[Modbus] ✍️  WriteCoil {}:{} addr={} val={}", host, port, coilAddress, value);
            return true;
        } catch (Exception e) {
            log.error("[Modbus] writeCoil FAILED {}:{} — {}", host, port, e.getMessage());
            return false;
        } finally {
            disconnect(conn);
        }
    }

    // ── Conversiones para Medidores ───────────────────────────

    /**
     * Convierte 2 registros Modbus de 16 bits a un float IEEE 754 de 32 bits.
     *
     * Muchos medidores (Schneider PM5000, ABB B24, Siemens SENTRON)
     * reportan valores como floats en 2 registros consecutivos.
     *
     * Orden de bytes: high word primero (Big-Endian).
     *
     * Ejemplo: voltaje = registersToFloat(r[0], r[1])
     */
    public double registersToFloat(int highWord, int lowWord) {
        int combined = (highWord << 16) | (lowWord & 0xFFFF);
        return Float.intBitsToFloat(combined);
    }

    /**
     * Convierte 2 registros a un entero de 32 bits sin signo.
     * Uso: acumulador de energía kWh.
     */
    public long registersToLong(int highWord, int lowWord) {
        return ((long)(highWord & 0xFFFF) << 16) | (lowWord & 0xFFFF);
    }

    /**
     * Escala un valor crudo con un factor.
     * Ejemplo: voltaje_real = scaleValue(rawValue, 0.1) para resolución 0.1V
     */
    public double scaleValue(int rawValue, double scale) {
        return rawValue * scale;
    }

    // ── Helpers de Conexión ───────────────────────────────────

    private TCPMasterConnection connect(String host, int port) throws Exception {
        InetAddress addr = InetAddress.getByName(host);
        TCPMasterConnection conn = new TCPMasterConnection(addr);
        conn.setPort(port);
        conn.setTimeout(timeoutMs);
        conn.connect();
        return conn;
    }

    private void disconnect(TCPMasterConnection conn) {
        if (conn != null && conn.isConnected()) {
            conn.close();
        }
    }

    public boolean isEnabled() {
        return enabled;
    }
}
