// dto/BehavioralAnalysisResult.java
package com.roboadvisor.dto;

import com.roboadvisor.entity.BehavioralBias;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class BehavioralAnalysisResult {
    private Double overallScore;
    private Double emotionalStabilityScore;
    private Double riskAwarenessScore;
    private List<BehavioralBias> detectedBiases;
    private Map<String, String> tradingPatterns;
}