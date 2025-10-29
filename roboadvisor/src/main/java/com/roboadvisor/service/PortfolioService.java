// service/PortfolioService.java
package com.roboadvisor.service;

import com.roboadvisor.dto.PortfolioDTO;
import com.roboadvisor.dto.PortfolioHoldingDTO;
import com.roboadvisor.dto.PortfolioRecommendationDTO;
import com.roboadvisor.entity.*;
import com.roboadvisor.repository.PortfolioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PortfolioService {
    private final PortfolioRepository portfolioRepository;
    private final MarketDataService marketDataService;
    private final MLService mlService;

    public List<Portfolio> getUserPortfolios(String userId) {
        return portfolioRepository.findByUserId(userId);
    }

    public Optional<Portfolio> getPortfolioById(String id) {
        return portfolioRepository.findById(id);
    }

    public Optional<Portfolio> getPortfolioWithHoldings(String id) {
        return portfolioRepository.findByIdWithHoldings(id);
    }

    @Transactional
    public Portfolio createPortfolio(Portfolio portfolio) {
        // Initialize with default values
        portfolio.setTotalValue(BigDecimal.ZERO);
        portfolio.setCashBalance(BigDecimal.valueOf(10000)); // Default starting cash
        portfolio.setRiskScore(5.0);
        portfolio.setDiversificationScore(0.0);

        return portfolioRepository.save(portfolio);
    }

    @Transactional
    public Portfolio updatePortfolioValue(String portfolioId) {
        Portfolio portfolio = portfolioRepository.findByIdWithHoldings(portfolioId)
                .orElseThrow(() -> new IllegalArgumentException("Portfolio not found"));

        BigDecimal totalValue = portfolio.getCashBalance();

        for (PortfolioHolding holding : portfolio.getHoldings()) {
            BigDecimal currentPrice = marketDataService.getCurrentPrice(holding.getSymbol())
                    .orElse(holding.getCurrentPrice());

            holding.setCurrentPrice(currentPrice);
            BigDecimal marketValue = currentPrice.multiply(holding.getQuantity());
            holding.setMarketValue(marketValue);

            totalValue = totalValue.add(marketValue);
        }

        portfolio.setTotalValue(totalValue);

        // Update allocations
        updatePortfolioAllocations(portfolio);

        return portfolioRepository.save(portfolio);
    }

    private void updatePortfolioAllocations(Portfolio portfolio) {
        BigDecimal totalValue = portfolio.getTotalValue();

        for (PortfolioHolding holding : portfolio.getHoldings()) {
            BigDecimal allocation = holding.getMarketValue()
                    .divide(totalValue, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            holding.setCurrentAllocation(allocation.doubleValue());
        }
    }

    @Transactional
    public void generateRecommendations(String portfolioId) {
        Portfolio portfolio = portfolioRepository.findByIdWithHoldings(portfolioId)
                .orElseThrow(() -> new IllegalArgumentException("Portfolio not found"));

        // Clear existing recommendations
        portfolio.getRecommendations().clear();

        // Generate AI-powered recommendations
        List<PortfolioRecommendation> recommendations = mlService.generatePortfolioRecommendations(portfolio);
        portfolio.getRecommendations().addAll(recommendations);

        portfolioRepository.save(portfolio);
    }

    public PortfolioDTO getPortfolioDTO(String portfolioId) {
        Portfolio portfolio = portfolioRepository.findByIdWithHoldings(portfolioId)
                .orElseThrow(() -> new IllegalArgumentException("Portfolio not found"));

        PortfolioDTO dto = PortfolioDTO.fromEntity(portfolio);

        // Convert holdings to DTOs
        List<PortfolioHoldingDTO> holdingDTOs = portfolio.getHoldings().stream()
                .map(this::convertToHoldingDTO)
                .collect(Collectors.toList());
        dto.setHoldings(holdingDTOs);

        // Convert recommendations to DTOs
        List<PortfolioRecommendationDTO> recommendationDTOs = portfolio.getRecommendations().stream()
                .map(PortfolioRecommendationDTO::fromEntity)
                .collect(Collectors.toList());
        dto.setRecommendations(recommendationDTOs);

        return dto;
    }

    private PortfolioHoldingDTO convertToHoldingDTO(PortfolioHolding holding) {
        PortfolioHoldingDTO dto = new PortfolioHoldingDTO();
        dto.setId(holding.getId());
        dto.setSymbol(holding.getSymbol());
        dto.setName(holding.getName());
        dto.setAssetClass(holding.getAssetClass());
        dto.setSector(holding.getSector());
        dto.setQuantity(holding.getQuantity());
        dto.setCurrentPrice(holding.getCurrentPrice());
        dto.setMarketValue(holding.getMarketValue());
        dto.setDailyChange(holding.getDailyChange());
        dto.setTotalReturn(holding.getTotalReturn());
        dto.setTargetAllocation(holding.getTargetAllocation());
        dto.setCurrentAllocation(holding.getCurrentAllocation());
        return dto;
    }
}