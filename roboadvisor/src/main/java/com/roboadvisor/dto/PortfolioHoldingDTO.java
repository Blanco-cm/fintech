// dto/PortfolioHoldingDTO.java
package com.roboadvisor.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class PortfolioHoldingDTO {
    private String id;
    private String symbol;
    private String name;
    private String assetClass;
    private String sector;
    private BigDecimal quantity;
    private BigDecimal currentPrice;
    private BigDecimal marketValue;
    private Double dailyChange;
    private Double totalReturn;
    private Double targetAllocation;
    private Double currentAllocation;
}