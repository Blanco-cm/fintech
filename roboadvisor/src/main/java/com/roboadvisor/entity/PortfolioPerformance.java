// entity/PortfolioPerformance.java
package com.roboadvisor.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "portfolio_performance")
@EqualsAndHashCode(callSuper = true)
public class PortfolioPerformance extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "portfolio_id", nullable = false)
    private Portfolio portfolio;

    private LocalDate date;
    private BigDecimal totalValue;
    private BigDecimal dailyReturn;
    private BigDecimal cumulativeReturn;

    private BigDecimal riskMetrics; // Sharpe ratio, etc.
    private BigDecimal volatility;

    @ElementCollection
    @CollectionTable(name = "performance_breakdown", joinColumns = @JoinColumn(name = "performance_id"))
    @MapKeyColumn(name = "asset_class")
    @Column(name = "return_value")
    private java.util.Map<String, BigDecimal> assetClassReturns = new java.util.HashMap<>();
}