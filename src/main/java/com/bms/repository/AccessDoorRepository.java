package com.bms.repository;
import com.bms.model.entity.AccessDoor;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import java.util.*;
@Repository
public interface AccessDoorRepository extends JpaRepository<AccessDoor, Long> {
    List<AccessDoor> findByFloor(String floor);
    Optional<AccessDoor> findByDoorCode(String doorCode);
    List<AccessDoor> findByAlarmActiveTrue();
    @Query("SELECT COUNT(d) FROM AccessDoor d WHERE d.status = 'LOCKED'")
    Long countLockedDoors();
}
