package com.bms.repository;
import com.bms.model.entity.HvacEquipment;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.*;
@Repository
public interface HvacEquipmentRepository extends JpaRepository<HvacEquipment, Long> {
    Optional<HvacEquipment> findByEquipmentCode(String code);
    @Query("SELECT e FROM HvacEquipment e WHERE e.nextMaintenance <= :date")
    List<HvacEquipment> findEquipmentDueForMaintenance(@Param("date") LocalDateTime date);
}
