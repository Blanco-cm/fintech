// dto/PortfolioDTO.java
package com.roboadvisor.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PortfolioDTO {
    private String id;
    private String userId;
    private String name;
    private BigDecimal totalValue;
    private BigDecimal cashBalance;
    private String riskLevel; // Changed from enum to String
    private Double riskScore;
    private Double diversificationScore;
    private List<PortfolioHoldingDTO> holdings;
    private List<PortfolioRecommendationDTO> recommendations;
    private LocalDateTime createdAt;

    public static PortfolioDTO fromEntity(com.roboadvisor.entity.Portfolio portfolio) {
        PortfolioDTO dto = new PortfolioDTO();
        dto.setId(portfolio.getId());
        dto.setUserId(portfolio.getUser() != null ? portfolio.getUser().getId() : null);
        dto.setName(portfolio.getName());
        dto.setTotalValue(portfolio.getTotalValue());
        dto.setCashBalance(portfolio.getCashBalance());
        dto.setRiskLevel(portfolio.getRiskLevel() != null ? portfolio.getRiskLevel().name() : "MEDIUM");
        dto.setRiskScore(portfolio.getRiskScore());
        dto.setDiversificationScore(portfolio.getDiversificationScore());
        dto.setCreatedAt(portfolio.getCreatedAt());
        return dto;
    }
}