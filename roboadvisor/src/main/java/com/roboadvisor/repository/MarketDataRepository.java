// repository/MarketDataRepository.java
package com.roboadvisor.repository;

import com.roboadvisor.entity.MarketData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface MarketDataRepository extends JpaRepository<MarketData, String> {
    Optional<MarketData> findBySymbol(String symbol);
    List<MarketData> findBySymbolIn(List<String> symbols);
    List<MarketData> findByAssetClass(String assetClass);
}