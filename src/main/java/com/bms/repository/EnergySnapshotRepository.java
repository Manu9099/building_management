package com.bms.repository;
import com.bms.model.entity.EnergySnapshot;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.*;
@Repository
public interface EnergySnapshotRepository extends JpaRepository<EnergySnapshot, Long> {
    @Query("SELECT s FROM EnergySnapshot s WHERE s.meter.id = :meterId AND s.recordedAt BETWEEN :from AND :to ORDER BY s.recordedAt")
    List<EnergySnapshot> findByMeterAndPeriod(@Param("meterId") Long meterId,
        @Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
}
