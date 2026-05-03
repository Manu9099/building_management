package com.bms.repository;
import com.bms.model.entity.AccessLog;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.*;
@Repository
public interface AccessLogRepository extends JpaRepository<AccessLog, Long> {
    Page<AccessLog> findAllByOrderByTimestampDesc(Pageable pageable);
    @Query("SELECT l FROM AccessLog l WHERE l.result = 'DENIED' AND l.timestamp > :since ORDER BY l.timestamp DESC")
    List<AccessLog> findRecentDeniedAccess(@Param("since") LocalDateTime since);
    @Query("SELECT COUNT(l) FROM AccessLog l WHERE l.result = 'DENIED' AND l.cardNumber = :card AND l.timestamp > :since")
    Long countDeniedAttempts(@Param("card") String cardNumber, @Param("since") LocalDateTime since);
}
