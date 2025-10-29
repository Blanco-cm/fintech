// entity/MarketData.java
package com.roboadvisor.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "market_data")
@EqualsAndHashCode(callSuper = true)
public class MarketData extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String symbol;
    private String name;
    private String assetClass;

    private BigDecimal currentPrice = BigDecimal.ZERO;
    private BigDecimal dailyChange = BigDecimal.ZERO;
    private BigDecimal dailyChangePercent = BigDecimal.ZERO;

    private BigDecimal openPrice = BigDecimal.ZERO;
    private BigDecimal highPrice = BigDecimal.ZERO;
    private BigDecimal lowPrice = BigDecimal.ZERO;
    private BigDecimal volume = BigDecimal.ZERO;

    private BigDecimal fiftyTwoWeekHigh = BigDecimal.ZERO;
    private BigDecimal fiftyTwoWeekLow = BigDecimal.ZERO;

    private LocalDateTime lastUpdated = LocalDateTime.now();

    private String sentiment = "NEUTRAL"; // Simplified from enum

    public MarketData() {
        // Default constructor
    }
}