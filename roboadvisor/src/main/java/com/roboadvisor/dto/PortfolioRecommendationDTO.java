// dto/PortfolioRecommendationDTO.java
package com.roboadvisor.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class PortfolioRecommendationDTO {
    private String id;
    private String type; // Changed from enum to String
    private String asset;
    private String symbol;
    private String action;
    private Double amount;
    private String reason;
    private BigDecimal expectedReturn;
    private BigDecimal riskImpact;
    private String priority; // Changed from enum to String
    private boolean implemented;

    public static PortfolioRecommendationDTO fromEntity(com.roboadvisor.entity.PortfolioRecommendation recommendation) {
        PortfolioRecommendationDTO dto = new PortfolioRecommendationDTO();
        dto.setId(recommendation.getId());
        dto.setType(recommendation.getType());
        dto.setAsset(recommendation.getAsset());
        dto.setSymbol(recommendation.getSymbol());
        dto.setAction(recommendation.getAction());
        dto.setAmount(recommendation.getAmount());
        dto.setReason(recommendation.getReason());
        dto.setExpectedReturn(recommendation.getExpectedReturn());
        dto.setRiskImpact(recommendation.getRiskImpact());
        dto.setPriority(recommendation.getPriority());
        dto.setImplemented(recommendation.isImplemented());
        return dto;
    }
}