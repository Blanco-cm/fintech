// service/TradingService.java
package com.roboadvisor.service;

import com.roboadvisor.dto.TradeDTO;
import com.roboadvisor.dto.TradeRequestDTO;
import com.roboadvisor.entity.*;
import com.roboadvisor.repository.TradeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TradingService {
    private final TradeRepository tradeRepository;
    private final PortfolioService portfolioService;
    private final BehavioralAnalysisService behavioralAnalysisService;
    private final MLService mlService;
    private final MarketDataService marketDataService;

    public List<Trade> getUserTrades(String userId) {
        return tradeRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public Trade executeTrade(User user, TradeRequestDTO tradeRequest) {
        log.info("Executing trade for user: {}, symbol: {}, action: {}",
                user.getId(), tradeRequest.getSymbol(), tradeRequest.getAction());

        // Validate trade request
        validateTradeRequest(tradeRequest);

        // Get current market price
        BigDecimal currentPrice = marketDataService.getCurrentPrice(tradeRequest.getSymbol())
                .orElseThrow(() -> new IllegalArgumentException("Invalid symbol: " + tradeRequest.getSymbol()));

        // Analyze behavioral context
        Trade.BehavioralContext behavioralContext = analyzeBehavioralContext(user, tradeRequest);

        // Risk assessment
        RiskAssessment riskAssessment = assessTradeRisk(user, tradeRequest, behavioralContext);

        // Create trade entity
        Trade trade = createTradeEntity(user, tradeRequest, currentPrice, behavioralContext, riskAssessment);

        // Execute trade if approved
        if (riskAssessment.isApproved()) {
            executePortfolioUpdate(user, trade);
            trade.setStatus(Trade.TradeStatus.EXECUTED);
            trade.setOrderId("ORD_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        } else {
            trade.setStatus(Trade.TradeStatus.REJECTED);
            trade.setRejectionReason(riskAssessment.getRejectionReason());
        }

        Trade savedTrade = tradeRepository.save(trade);

        // Trigger behavioral analysis
        behavioralAnalysisService.analyzeUserBehavior(user.getId());

        return savedTrade;
    }

    private void validateTradeRequest(TradeRequestDTO tradeRequest) {
        if (tradeRequest.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        if (tradeRequest.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be positive");
        }
    }

    private Trade.BehavioralContext analyzeBehavioralContext(User user, TradeRequestDTO tradeRequest) {
        // Get recent trading activity
        List<Trade> recentTrades = tradeRepository.findRecentTradesByUserId(
                user.getId(), java.time.LocalDateTime.now().minusHours(24));

        // Use ML to analyze behavioral context
        return mlService.analyzeTradeContext(user, tradeRequest, recentTrades);
    }

    private RiskAssessment assessTradeRisk(User user, TradeRequestDTO tradeRequest,
                                           Trade.BehavioralContext behavioralContext) {
        RiskAssessment assessment = new RiskAssessment();

        // Check for behavioral red flags
        if (behavioralContext != Trade.BehavioralContext.NORMAL) {
            assessment.setApproved(false);
            assessment.setRejectionReason("Trade blocked due to behavioral concerns: " + behavioralContext);
            return assessment;
        }

        // Check trading frequency
        Long recentTradeCount = tradeRepository.countTradesSince(
                user.getId(), java.time.LocalDateTime.now().minusHours(1));
        if (recentTradeCount > 5) {
            assessment.setApproved(false);
            assessment.setRejectionReason("Too many trades in short period. Cooling off period required.");
            return assessment;
        }

        // Portfolio-level risk checks
        if (!isTradeWithinRiskLimits(user, tradeRequest)) {
            assessment.setApproved(false);
            assessment.setRejectionReason("Trade exceeds portfolio risk limits");
            return assessment;
        }

        assessment.setApproved(true);
        assessment.setRiskLevel("MEDIUM");
        return assessment;
    }

    private boolean isTradeWithinRiskLimits(User user, TradeRequestDTO tradeRequest) {
        // Implement portfolio risk limit checks
        // This would check concentration limits, sector exposure, etc.
        return true; // Simplified for example
    }

    private Trade createTradeEntity(User user, TradeRequestDTO tradeRequest, BigDecimal currentPrice,
                                    Trade.BehavioralContext behavioralContext, RiskAssessment riskAssessment) {
        Trade trade = new Trade();
        trade.setUser(user);
        trade.setSymbol(tradeRequest.getSymbol());
        trade.setAssetName(marketDataService.getAssetName(tradeRequest.getSymbol()));
        trade.setAction(tradeRequest.getAction());
        trade.setQuantity(tradeRequest.getQuantity());
        trade.setPrice(currentPrice);
        trade.setTotalAmount(currentPrice.multiply(tradeRequest.getQuantity()));
        trade.setStatus(Trade.TradeStatus.PENDING);
        trade.setBehavioralContext(behavioralContext);
        trade.setRiskAssessment(riskAssessment.getRiskLevel());
        trade.setAiApproved(riskAssessment.isApproved());

        return trade;
    }

    private void executePortfolioUpdate(User user, Trade trade) {
        // Implement portfolio update logic
        // This would update the user's portfolio holdings and cash balance
        log.info("Updating portfolio for trade: {}", trade.getId());
    }

    public List<TradeDTO> getUserTradeDTOs(String userId) {
        List<Trade> trades = getUserTrades(userId);
        return trades.stream()
                .map(TradeDTO::fromEntity)
                .collect(java.util.stream.Collectors.toList());
    }

    // Helper class for risk assessment
    private static class RiskAssessment {
        private boolean approved;
        private String rejectionReason;
        private String riskLevel;

        // Getters and setters
        public boolean isApproved() { return approved; }
        public void setApproved(boolean approved) { this.approved = approved; }
        public String getRejectionReason() { return rejectionReason; }
        public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
        public String getRiskLevel() { return riskLevel; }
        public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }
    }
}