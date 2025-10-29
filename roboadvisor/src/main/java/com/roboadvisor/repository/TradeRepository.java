// repository/TradeRepository.java
package com.roboadvisor.repository;

import com.roboadvisor.entity.Trade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TradeRepository extends JpaRepository<Trade, String> {
    List<Trade> findByUserIdOrderByCreatedAtDesc(String userId);

    @Query("SELECT t FROM Trade t WHERE t.user.id = :userId AND t.createdAt >= :startDate ORDER BY t.createdAt DESC")
    List<Trade> findRecentTradesByUserId(@Param("userId") String userId, @Param("startDate") LocalDateTime startDate);

    @Query("SELECT COUNT(t) FROM Trade t WHERE t.user.id = :userId AND t.createdAt >= :startDate")
    Long countTradesSince(@Param("userId") String userId, @Param("startDate") LocalDateTime startDate);

    @Query("SELECT t FROM Trade t WHERE t.user.id = :userId AND t.behavioralContext != 'NORMAL' ORDER BY t.createdAt DESC")
    List<Trade> findBehavioralTradesByUserId(@Param("userId") String userId);
}