// repository/BehavioralProfileRepository.java
package com.roboadvisor.repository;

import com.roboadvisor.entity.BehavioralProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface BehavioralProfileRepository extends JpaRepository<BehavioralProfile, String> {
    Optional<BehavioralProfile> findByUserId(String userId);

    @Query("SELECT bp FROM BehavioralProfile bp LEFT JOIN FETCH bp.detectedBiases WHERE bp.user.id = :userId")
    Optional<BehavioralProfile> findByUserIdWithBiases(@Param("userId") String userId);

    @Query("SELECT bp FROM BehavioralProfile bp LEFT JOIN FETCH bp.activeAlerts WHERE bp.user.id = :userId")
    Optional<BehavioralProfile> findByUserIdWithAlerts(@Param("userId") String userId);
}