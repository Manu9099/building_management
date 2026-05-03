package com.bms.repository;
import com.bms.model.entity.SystemAlert;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.*;
@Repository
public interface SystemAlertRepository extends JpaRepository<SystemAlert, Long> {
    List<SystemAlert> findByResolvedFalseOrderByCreatedAtDesc();
    @Query("SELECT COUNT(a) FROM SystemAlert a WHERE a.resolved = false")
    Long countActiveAlerts();
    @Query("SELECT COUNT(a) FROM SystemAlert a WHERE a.severity = 'CRITICAL' AND a.resolved = false")
    Long countCriticalAlerts();
    @Query("SELECT a FROM SystemAlert a WHERE a.category = :cat AND a.resolved = false ORDER BY a.createdAt DESC")
    List<SystemAlert> findActiveByCategoryDesc(@Param("cat") String category);
    Page<SystemAlert> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
