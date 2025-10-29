// repository/PortfolioRepository.java
package com.roboadvisor.repository;

import com.roboadvisor.entity.Portfolio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PortfolioRepository extends JpaRepository<Portfolio, String> {
    List<Portfolio> findByUserId(String userId);

    @Query("SELECT p FROM Portfolio p LEFT JOIN FETCH p.holdings WHERE p.id = :id")
    Optional<Portfolio> findByIdWithHoldings(@Param("id") String id);

    @Query("SELECT p FROM Portfolio p LEFT JOIN FETCH p.recommendations WHERE p.id = :id")
    Optional<Portfolio> findByIdWithRecommendations(@Param("id") String id);

    @Query("SELECT p FROM Portfolio p LEFT JOIN FETCH p.performanceHistory WHERE p.id = :id")
    Optional<Portfolio> findByIdWithPerformance(@Param("id") String id);
}