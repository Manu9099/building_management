package com.bms.repository;
import com.bms.model.entity.HvacZone;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.*;
@Repository
public interface HvacZoneRepository extends JpaRepository<HvacZone, Long> {
    List<HvacZone> findByFloor(String floor);
    Optional<HvacZone> findByZoneCode(String zoneCode);
    @Query("SELECT AVG(z.currentTemperature) FROM HvacZone z WHERE z.status != 'OFFLINE'")
    Double findAverageTemperature();
    @Query("SELECT COUNT(z) FROM HvacZone z WHERE z.status = 'CRITICAL'")
    Long countCriticalZones();
    @Query("SELECT SUM(z.energyConsumptionKw) FROM HvacZone z WHERE z.mode != 'OFF'")
    Double sumTotalEnergyConsumption();
}
