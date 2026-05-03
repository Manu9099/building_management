package com.bms.repository;
import com.bms.model.entity.EnergyMeter;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import java.util.*;
@Repository
public interface EnergyMeterRepository extends JpaRepository<EnergyMeter, Long> {
    Optional<EnergyMeter> findByMeterCode(String meterCode);
    List<EnergyMeter> findByCircuit(String circuit);
    @Query("SELECT SUM(m.activePowerKw) FROM EnergyMeter m WHERE m.status = 'ONLINE'")
    Double sumTotalActivePower();
}
