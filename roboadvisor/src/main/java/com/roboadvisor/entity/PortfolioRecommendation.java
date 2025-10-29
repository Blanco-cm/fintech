// entity/PortfolioRecommendation.java
package com.roboadvisor.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Data
@Entity
@Table(name = "portfolio_recommendations")
@EqualsAndHashCode(callSuper = true)
public class PortfolioRecommendation extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "portfolio_id", nullable = false)
    private Portfolio portfolio;

    private String type = "REBALANCE";
    private String asset = "Stocks";
    private String symbol = "";
    private String action = "BUY";
    private Double amount = 0.0;
    private String reason = "Portfolio optimization";
    private BigDecimal expectedReturn = BigDecimal.ZERO;
    private BigDecimal riskImpact = BigDecimal.ZERO;
    private String priority = "MEDIUM";
    private boolean implemented = false;

    public PortfolioRecommendation() {
        // Default constructor
    }
}