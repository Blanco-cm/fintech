// service/BehavioralAnalysisService.java
package com.roboadvisor.service;

import com.roboadvisor.dto.BehavioralAnalysisResult;
import com.roboadvisor.dto.BehavioralProfileDTO;
import com.roboadvisor.dto.BehavioralBiasDTO;
import com.roboadvisor.dto.BehavioralAlertDTO;
import com.roboadvisor.entity.BehavioralProfile;
import com.roboadvisor.entity.BehavioralBias;
import com.roboadvisor.entity.BehavioralAlert;
import com.roboadvisor.entity.User;
import com.roboadvisor.entity.Trade;
import com.roboadvisor.repository.BehavioralProfileRepository;
import com.roboadvisor.repository.TradeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BehavioralAnalysisService {
    private final BehavioralProfileRepository behavioralProfileRepository;
    private final TradeRepository tradeRepository;
    private final MLService mlService;

    public Optional<BehavioralProfile> getBehavioralProfile(String userId) {
        return behavioralProfileRepository.findByUserId(userId);
    }

    public Optional<BehavioralProfile> getBehavioralProfileWithBiases(String userId) {
        return behavioralProfileRepository.findByUserIdWithBiases(userId);
    }

    @Transactional
    public BehavioralProfile createBehavioralProfile(User user) {
        BehavioralProfile profile = new BehavioralProfile();
        profile.setUser(user);
        profile.setOverallScore(75.0);
        profile.setEmotionalStabilityScore(70.0);
        profile.setRiskAwarenessScore(80.0);
        profile.setRiskProfile("BALANCED");
        profile.setTradingStyle("STRATEGIC");

        return behavioralProfileRepository.save(profile);
    }

    @Async
    @Transactional
    public void analyzeUserBehavior(String userId) {
        log.info("Starting behavioral analysis for user: {}", userId);

        try {
            BehavioralProfile profile = behavioralProfileRepository.findByUserId(userId)
                    .orElseThrow(() -> new IllegalArgumentException("Behavioral profile not found for user: " + userId));

            // Get recent trading activity
            List<Trade> recentTrades = tradeRepository.findRecentTradesByUserId(
                    userId, LocalDateTime.now().minusDays(30));

            // Analyze trading patterns using ML
            BehavioralAnalysisResult analysisResult = mlService.analyzeTradingBehavior(recentTrades);

            // Update behavioral profile
            updateBehavioralProfile(profile, analysisResult);

            // Generate alerts for concerning behaviors
            generateBehavioralAlerts(profile, analysisResult);

            behavioralProfileRepository.save(profile);
            log.info("Completed behavioral analysis for user: {}", userId);
        } catch (Exception e) {
            log.error("Error during behavioral analysis for user: {}", userId, e);
        }
    }

    private void updateBehavioralProfile(BehavioralProfile profile, BehavioralAnalysisResult result) {
        if (result.getOverallScore() != null) {
            profile.setOverallScore(result.getOverallScore());
        }
        if (result.getEmotionalStabilityScore() != null) {
            profile.setEmotionalStabilityScore(result.getEmotionalStabilityScore());
        }
        if (result.getRiskAwarenessScore() != null) {
            profile.setRiskAwarenessScore(result.getRiskAwarenessScore());
        }
        if (result.getTradingPatterns() != null) {
            profile.setTradingPatterns(result.getTradingPatterns());
        }

        // Update detected biases
        if (result.getDetectedBiases() != null) {
            profile.getDetectedBiases().clear();
            for (BehavioralBias bias : result.getDetectedBiases()) {
                bias.setBehavioralProfile(profile);
                profile.getDetectedBiases().add(bias);
            }
        }
    }

    private void generateBehavioralAlerts(BehavioralProfile profile, BehavioralAnalysisResult result) {
        // Clear resolved alerts
        profile.getActiveAlerts().removeIf(BehavioralAlert::getResolved);

        if (result.getDetectedBiases() != null) {
            for (BehavioralBias bias : result.getDetectedBiases()) {
                if (bias.getSeverity() != null && bias.getSeverity() > 0.7) {
                    BehavioralAlert alert = createAlertForBias(profile, bias);
                    profile.getActiveAlerts().add(alert);
                }
            }
        }
    }

    private BehavioralAlert createAlertForBias(BehavioralProfile profile, BehavioralBias bias) {
        BehavioralAlert alert = new BehavioralAlert();
        alert.setBehavioralProfile(profile);
        alert.setType("BEHAVIORAL_BIAS_DETECTED");
        alert.setTitle("High " + bias.getType() + " Bias Detected");
        alert.setMessage(bias.getDescription() + ". " + bias.getImpact());
        alert.setSeverity("HIGH");
        alert.setIntervention("EDUCATIONAL_CONTENT");
        alert.setAcknowledged(false);
        alert.setResolved(false);

        return alert;
    }

    @Transactional
    public void acknowledgeAlert(String alertId) {
        log.info("Acknowledging alert: {}", alertId);
        // Implementation would find the alert by ID and mark it as acknowledged
    }

    public BehavioralProfileDTO getBehavioralProfileDTO(String userId) {
        BehavioralProfile profile = behavioralProfileRepository.findByUserIdWithBiases(userId)
                .orElseThrow(() -> new IllegalArgumentException("Behavioral profile not found for user: " + userId));

        return convertToDTO(profile);
    }

    private BehavioralProfileDTO convertToDTO(BehavioralProfile profile) {
        BehavioralProfileDTO dto = new BehavioralProfileDTO();
        dto.setId(profile.getId());
        dto.setUserId(profile.getUser() != null ? profile.getUser().getId() : null);
        dto.setOverallScore(profile.getOverallScore());
        dto.setEmotionalStabilityScore(profile.getEmotionalStabilityScore());
        dto.setRiskAwarenessScore(profile.getRiskAwarenessScore());
        dto.setTradingPatterns(profile.getTradingPatterns());
        dto.setRiskProfile(profile.getRiskProfile());
        dto.setTradingStyle(profile.getTradingStyle());
        dto.setLastAnalysis(profile.getUpdatedAt());

        // Convert biases to DTOs
        if (profile.getDetectedBiases() != null) {
            List<BehavioralBiasDTO> biasDTOs = profile.getDetectedBiases().stream()
                    .map(BehavioralBiasDTO::fromEntity)
                    .collect(Collectors.toList());
            dto.setDetectedBiases(biasDTOs);
        }

        // Convert alerts to DTOs
        if (profile.getActiveAlerts() != null) {
            List<BehavioralAlertDTO> alertDTOs = profile.getActiveAlerts().stream()
                    .map(BehavioralAlertDTO::fromEntity)
                    .collect(Collectors.toList());
            dto.setActiveAlerts(alertDTOs);
        }

        return dto;
    }
}