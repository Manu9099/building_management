package com.bms.repository;
import com.bms.model.entity.LightingCircuit;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import java.util.*;
@Repository
public interface LightingCircuitRepository extends JpaRepository<LightingCircuit, Long> {
    List<LightingCircuit> findByFloor(String floor);
    List<LightingCircuit> findByIsOn(Boolean isOn);
    Optional<LightingCircuit> findByCircuitCode(String code);
    @Query("SELECT SUM(c.powerConsumptionKw) FROM LightingCircuit c WHERE c.isOn = true")
    Double sumActivePowerConsumption();
    @Query("SELECT COUNT(c) FROM LightingCircuit c WHERE c.isOn = true")
    Long countActiveCircuits();
}
