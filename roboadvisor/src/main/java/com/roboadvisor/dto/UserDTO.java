// dto/UserDTO.java
package com.roboadvisor.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Data
public class UserDTO {
    private String id;
    private String email;
    private String firstName;
    private String lastName;
    private String riskTolerance; // Changed from enum to String
    private Integer investmentHorizon;
    private BigDecimal annualIncome;
    private BigDecimal netWorth;
    private String investmentGoals;
    private Map<String, String> financialPreferences;
    private LocalDateTime createdAt;

    public static UserDTO fromEntity(com.roboadvisor.entity.User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setRiskTolerance(user.getRiskTolerance() != null ? user.getRiskTolerance().name() : "MODERATE");
        dto.setInvestmentHorizon(user.getInvestmentHorizon());
        dto.setAnnualIncome(BigDecimal.valueOf(user.getAnnualIncome() != null ? user.getAnnualIncome() : 0.0));
        dto.setNetWorth(BigDecimal.valueOf(user.getNetWorth() != null ? user.getNetWorth() : 0.0));
        dto.setInvestmentGoals(user.getInvestmentGoals());
        dto.setFinancialPreferences(user.getFinancialPreferences());
        dto.setCreatedAt(user.getCreatedAt());
        return dto;
    }
}