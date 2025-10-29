// entity/PortfolioHolding.java
package com.roboadvisor.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Data
@Entity
@Table(name = "portfolio_holdings")
@EqualsAndHashCode(callSuper = true)
public class PortfolioHolding extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "portfolio_id", nullable = false)
    private Portfolio portfolio;

    private String symbol;
    private String name;
    private String assetClass;
    private String sector;

    private BigDecimal quantity;
    private BigDecimal averagePrice;
    private BigDecimal currentPrice;
    private BigDecimal marketValue;

    private Double dailyChange;
    private Double totalReturn;

    private Double targetAllocation;
    private Double currentAllocation;
}