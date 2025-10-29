// dto/BehavioralProfileDTO.java
package com.roboadvisor.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
public class BehavioralProfileDTO {
    private String id;
    private String userId;
    private Double overallScore;
    private Double emotionalStabilityScore;
    private Double riskAwarenessScore;
    private List<BehavioralBiasDTO> detectedBiases;
    private List<BehavioralAlertDTO> activeAlerts;
    private Map<String, String> tradingPatterns;
    private String riskProfile;
    private String tradingStyle;
    private LocalDateTime lastAnalysis;
}