// entity/Portfolio.java
package com.roboadvisor.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "portfolios")
@EqualsAndHashCode(callSuper = true)
public class Portfolio extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private String name = "Main Portfolio";
    private BigDecimal totalValue = BigDecimal.ZERO;
    private BigDecimal cashBalance = BigDecimal.valueOf(10000);

    @Enumerated(EnumType.STRING)
    private RiskLevel riskLevel = RiskLevel.MEDIUM;

    private Double riskScore = 5.0;
    private Double diversificationScore = 0.0;

    @OneToMany(mappedBy = "portfolio", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<PortfolioHolding> holdings = new ArrayList<>();

    @OneToMany(mappedBy = "portfolio", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<PortfolioRecommendation> recommendations = new ArrayList<>();

    @OneToMany(mappedBy = "portfolio", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<PortfolioPerformance> performanceHistory = new ArrayList<>();

    public enum RiskLevel {
        LOW, MEDIUM, HIGH
    }

    public Portfolio() {
        this.holdings = new ArrayList<>();
        this.recommendations = new ArrayList<>();
        this.performanceHistory = new ArrayList<>();
    }
}