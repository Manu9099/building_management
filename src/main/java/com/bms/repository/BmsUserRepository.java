package com.bms.repository;
import com.bms.model.entity.BmsUser;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import java.util.*;
@Repository
public interface BmsUserRepository extends JpaRepository<BmsUser, Long> {
    Optional<BmsUser> findByUsername(String username);
    boolean existsByUsername(String username);
    List<BmsUser> findByActiveTrue();
}
