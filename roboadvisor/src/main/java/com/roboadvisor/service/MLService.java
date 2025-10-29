// service/MLService.java
package com.roboadvisor.service;

import com.roboadvisor.dto.BehavioralAnalysisResult;
import com.roboadvisor.dto.TradeRequestDTO;
import com.roboadvisor.entity.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Slf4j
@Service
public class MLService {

    public BehavioralAnalysisResult analyzeTradingBehavior(List<Trade> recentTrades) {
        log.info("Analyzing trading behavior for {} trades", recentTrades.size());

        BehavioralAnalysisResult result = new BehavioralAnalysisResult();

        if (recentTrades == null || recentTrades.isEmpty()) {
            // Return default values for empty trade history
            result.setOverallScore(80.0);
            result.setEmotionalStabilityScore(75.0);
            result.setRiskAwarenessScore(70.0);
            result.setDetectedBiases(new ArrayList<>());
            result.setTradingPatterns(new HashMap<>());
            return result;
        }

        // Calculate basic metrics
        double tradeFrequency = calculateTradeFrequency(recentTrades);
        double winRate = calculateWinRate(recentTrades);
        double averageHoldingPeriod = calculateAverageHoldingPeriod(recentTrades);

        // Detect biases
        List<BehavioralBias> biases = detectBehavioralBiases(recentTrades);
        result.setDetectedBiases(biases);

        // Calculate scores
        result.setOverallScore(calculateOverallScore(biases, tradeFrequency, winRate));
        result.setEmotionalStabilityScore(calculateEmotionalStabilityScore(biases));
        result.setRiskAwarenessScore(calculateRiskAwarenessScore(recentTrades));

        // Identify patterns
        Map<String, String> patterns = identifyTradingPatterns(recentTrades);
        result.setTradingPatterns(patterns);

        return result;
    }

    public List<PortfolioRecommendation> generatePortfolioRecommendations(Portfolio portfolio) {
        log.info("Generating portfolio recommendations for portfolio: {}", portfolio.getId());

        List<PortfolioRecommendation> recommendations = new ArrayList<>();

        if (portfolio == null) {
            return recommendations;
        }

        // Analyze current allocation vs target
        Map<String, Double> currentAllocation = calculateCurrentAllocation(portfolio);
        String riskLevel = portfolio.getRiskLevel() != null ? portfolio.getRiskLevel().name() : "MEDIUM";
        Map<String, Double> targetAllocation = calculateTargetAllocation(riskLevel);

        // Generate rebalancing recommendations
        recommendations.addAll(generateRebalancingRecommendations(portfolio, currentAllocation, targetAllocation));

        // Generate risk-based recommendations
        recommendations.addAll(generateRiskRecommendations(portfolio));

        // Generate behavioral recommendations
        recommendations.addAll(generateBehavioralRecommendations(portfolio));

        return recommendations;
    }

    public Trade.BehavioralContext analyzeTradeContext(User user, TradeRequestDTO tradeRequest,
                                                       List<Trade> recentTrades) {
        if (tradeRequest == null) {
            return Trade.BehavioralContext.NORMAL;
        }

        // Check for overtrading
        if (recentTrades != null && recentTrades.size() > 10) {
            return Trade.BehavioralContext.OVERTRADING;
        }

        // Check for panic selling
        if (tradeRequest.getAction() == Trade.TradeAction.SELL &&
                recentTrades != null &&
                recentTrades.stream().filter(t -> t.getAction() == Trade.TradeAction.SELL).count() > 3) {
            return Trade.BehavioralContext.PANIC_SELLING;
        }

        // Check for herding behavior (simplified)
        if (isPopularTrade(tradeRequest.getSymbol(), tradeRequest.getAction())) {
            return Trade.BehavioralContext.HERDING;
        }

        return Trade.BehavioralContext.NORMAL;
    }

    private double calculateTradeFrequency(List<Trade> trades) {
        if (trades == null || trades.isEmpty()) {
            return 0.0;
        }

        long days = 30; // Analysis period
        return (double) trades.size() / days;
    }

    private double calculateWinRate(List<Trade> trades) {
        if (trades == null || trades.isEmpty()) {
            return 0.0;
        }

        long profitableTrades = trades.stream()
                .filter(trade -> calculateTradeReturn(trade) > 0)
                .count();
        return (double) profitableTrades / trades.size();
    }

    private double calculateTradeReturn(Trade trade) {
        // Simplified return calculation
        return Math.random() * 20 - 10; // -10% to +10%
    }

    private double calculateAverageHoldingPeriod(List<Trade> trades) {
        // Simplified holding period calculation
        return 5.0; // days
    }

    private List<BehavioralBias> detectBehavioralBiases(List<Trade> trades) {
        List<BehavioralBias> biases = new ArrayList<>();

        if (trades == null) {
            return biases;
        }

        // Detect overtrading
        if (trades.size() > 20) {
            biases.add(createBias("OVERTRADING", 0.8,
                    "High trading frequency detected", "May lead to increased transaction costs and emotional decisions"));
        }

        // Detect loss aversion (simplified)
        long sellingWinners = trades.stream()
                .filter(t -> t.getAction() == Trade.TradeAction.SELL && calculateTradeReturn(t) > 0)
                .count();
        long holdingLosers = trades.stream()
                .filter(t -> t.getAction() == Trade.TradeAction.BUY && calculateTradeReturn(t) < 0)
                .count();

        if (sellingWinners > holdingLosers * 2) {
            biases.add(createBias("LOSS_AVERSION", 0.6,
                    "Selling winners too quickly while holding losers", "May limit upside potential and increase losses"));
        }

        return biases;
    }

    private BehavioralBias createBias(String type, double severity, String description, String impact) {
        BehavioralBias bias = new BehavioralBias();
        bias.setType(type);
        bias.setSeverity(severity);
        bias.setDescription(description);
        bias.setImpact(impact);
        bias.setMitigationStrategy("Consider implementing trading rules and periodic reviews");
        bias.setActive(true);
        return bias;
    }

    private double calculateOverallScore(List<BehavioralBias> biases, double tradeFrequency, double winRate) {
        double baseScore = 80.0;

        if (biases != null) {
            for (BehavioralBias bias : biases) {
                baseScore -= bias.getSeverity() * 10;
            }
        }

        // Adjust for trade frequency
        if (tradeFrequency > 1.0) baseScore -= 5;
        if (tradeFrequency > 2.0) baseScore -= 10;

        // Reward for good win rate
        if (winRate > 0.6) baseScore += 5;

        return Math.max(0, Math.min(100, baseScore));
    }

    private double calculateEmotionalStabilityScore(List<BehavioralBias> biases) {
        double score = 75.0;

        if (biases != null) {
            for (BehavioralBias bias : biases) {
                if ("PANIC_SELLING".equals(bias.getType()) || "OVERTRADING".equals(bias.getType())) {
                    score -= bias.getSeverity() * 15;
                }
            }
        }

        return Math.max(0, Math.min(100, score));
    }

    private double calculateRiskAwarenessScore(List<Trade> trades) {
        // Simplified risk awareness calculation
        return 70.0 + (Math.random() * 20); // 70-90
    }

    private Map<String, String> identifyTradingPatterns(List<Trade> trades) {
        Map<String, String> patterns = new HashMap<>();

        if (trades == null || trades.isEmpty()) {
            patterns.put("frequency", "low");
            patterns.put("preferred_action", "none");
            patterns.put("time_of_day", "unknown");
            patterns.put("emotional_triggers", "none");
            return patterns;
        }

        patterns.put("frequency", trades.size() > 15 ? "high" : "normal");

        long buyCount = trades.stream().filter(t -> t.getAction() == Trade.TradeAction.BUY).count();
        long sellCount = trades.stream().filter(t -> t.getAction() == Trade.TradeAction.SELL).count();
        patterns.put("preferred_action", buyCount > sellCount ? "buying" : "selling");

        patterns.put("time_of_day", "varied");
        patterns.put("emotional_triggers", "market_volatility");

        return patterns;
    }

    private Map<String, Double> calculateCurrentAllocation(Portfolio portfolio) {
        Map<String, Double> allocation = new HashMap<>();
        // Simplified allocation calculation
        allocation.put("Stocks", 60.0);
        allocation.put("Bonds", 25.0);
        allocation.put("Cash", 10.0);
        allocation.put("Real Estate", 5.0);
        return allocation;
    }

    private Map<String, Double> calculateTargetAllocation(String riskLevel) {
        Map<String, Double> target = new HashMap<>();

        switch (riskLevel) {
            case "LOW":
                target.put("Stocks", 40.0);
                target.put("Bonds", 40.0);
                target.put("Cash", 15.0);
                target.put("Real Estate", 5.0);
                break;
            case "MEDIUM":
                target.put("Stocks", 60.0);
                target.put("Bonds", 25.0);
                target.put("Cash", 10.0);
                target.put("Real Estate", 5.0);
                break;
            case "HIGH":
                target.put("Stocks", 80.0);
                target.put("Bonds", 15.0);
                target.put("Cash", 3.0);
                target.put("Real Estate", 2.0);
                break;
            default:
                target.put("Stocks", 60.0);
                target.put("Bonds", 25.0);
                target.put("Cash", 10.0);
                target.put("Real Estate", 5.0);
        }

        return target;
    }

    private List<PortfolioRecommendation> generateRebalancingRecommendations(
            Portfolio portfolio, Map<String, Double> current, Map<String, Double> target) {
        List<PortfolioRecommendation> recommendations = new ArrayList<>();

        for (String assetClass : target.keySet()) {
            double currentAlloc = current.getOrDefault(assetClass, 0.0);
            double targetAlloc = target.get(assetClass);
            double difference = currentAlloc - targetAlloc;

            if (Math.abs(difference) > 5.0) {
                PortfolioRecommendation rec = new PortfolioRecommendation();
                rec.setPortfolio(portfolio);
                rec.setType("REBALANCE");
                rec.setAsset(assetClass);
                rec.setAction(difference > 0 ? "SELL" : "BUY");
                rec.setAmount(Math.abs(difference));
                rec.setReason("Portfolio rebalancing required to maintain target allocation");
                rec.setExpectedReturn(BigDecimal.valueOf(0.5));
                rec.setRiskImpact(BigDecimal.valueOf(-0.2));
                rec.setPriority(difference > 10 ? "HIGH" : "MEDIUM");

                recommendations.add(rec);
            }
        }

        return recommendations;
    }

    private List<PortfolioRecommendation> generateRiskRecommendations(Portfolio portfolio) {
        List<PortfolioRecommendation> recommendations = new ArrayList<>();

        if (portfolio.getRiskScore() != null && portfolio.getRiskScore() > 7.0) {
            PortfolioRecommendation rec = new PortfolioRecommendation();
            rec.setPortfolio(portfolio);
            rec.setType("RISK_ADJUSTMENT");
            rec.setAsset("Portfolio");
            rec.setAction("ADJUST");
            rec.setAmount(10.0);
            rec.setReason("High portfolio risk detected. Consider reducing equity exposure.");
            rec.setExpectedReturn(BigDecimal.valueOf(-1.0));
            rec.setRiskImpact(BigDecimal.valueOf(-2.0));
            rec.setPriority("MEDIUM");

            recommendations.add(rec);
        }

        return recommendations;
    }

    private List<PortfolioRecommendation> generateBehavioralRecommendations(Portfolio portfolio) {
        List<PortfolioRecommendation> recommendations = new ArrayList<>();

        if (portfolio.getDiversificationScore() != null && portfolio.getDiversificationScore() < 60.0) {
            PortfolioRecommendation rec = new PortfolioRecommendation();
            rec.setPortfolio(portfolio);
            rec.setType("DIVERSIFICATION");
            rec.setAsset("International Stocks");
            rec.setAction("BUY");
            rec.setAmount(15.0);
            rec.setReason("Low portfolio diversification. Consider adding international exposure.");
            rec.setExpectedReturn(BigDecimal.valueOf(1.5));
            rec.setRiskImpact(BigDecimal.valueOf(-1.0));
            rec.setPriority("LOW");

            recommendations.add(rec);
        }

        return recommendations;
    }

    private boolean isPopularTrade(String symbol, Trade.TradeAction action) {
        if (symbol == null) {
            return false;
        }

        Set<String> popularBuys = Set.of("AAPL", "MSFT", "GOOGL");
        Set<String> popularSells = Set.of("TSLA", "NFLX");

        return (action == Trade.TradeAction.BUY && popularBuys.contains(symbol)) ||
                (action == Trade.TradeAction.SELL && popularSells.contains(symbol));
    }
}