// controller/PortfolioController.java
package com.roboadvisor.controller;

import com.roboadvisor.dto.ApiResponse;
import com.roboadvisor.dto.PortfolioDTO;
import com.roboadvisor.entity.Portfolio;
import com.roboadvisor.service.PortfolioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/portfolios")
@RequiredArgsConstructor
public class PortfolioController {
    private final PortfolioService portfolioService;

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<PortfolioDTO>>> getUserPortfolios(@PathVariable String userId) {
        List<Portfolio> portfolios = portfolioService.getUserPortfolios(userId);
        List<PortfolioDTO> portfolioDTOs = portfolios.stream()
                .map(portfolioService::getPortfolioDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(ApiResponse.success(portfolioDTOs));
    }

    @GetMapping("/{portfolioId}")
    public ResponseEntity<ApiResponse<PortfolioDTO>> getPortfolio(@PathVariable String portfolioId) {
        PortfolioDTO portfolioDTO = portfolioService.getPortfolioDTO(portfolioId);
        return ResponseEntity.ok(ApiResponse.success(portfolioDTO));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PortfolioDTO>> createPortfolio(@RequestBody Portfolio portfolio) {
        Portfolio createdPortfolio = portfolioService.createPortfolio(portfolio);
        PortfolioDTO portfolioDTO = portfolioService.getPortfolioDTO(createdPortfolio.getId());

        return ResponseEntity.ok(ApiResponse.success(portfolioDTO, "Portfolio created successfully"));
    }

    @PutMapping("/{portfolioId}/update-value")
    public ResponseEntity<ApiResponse<PortfolioDTO>> updatePortfolioValue(@PathVariable String portfolioId) {
        Portfolio updatedPortfolio = portfolioService.updatePortfolioValue(portfolioId);
        PortfolioDTO portfolioDTO = portfolioService.getPortfolioDTO(updatedPortfolio.getId());

        return ResponseEntity.ok(ApiResponse.success(portfolioDTO, "Portfolio value updated"));
    }

    @PostMapping("/{portfolioId}/generate-recommendations")
    public ResponseEntity<ApiResponse<PortfolioDTO>> generateRecommendations(@PathVariable String portfolioId) {
        portfolioService.generateRecommendations(portfolioId);
        PortfolioDTO portfolioDTO = portfolioService.getPortfolioDTO(portfolioId);

        return ResponseEntity.ok(ApiResponse.success(portfolioDTO, "Recommendations generated"));
    }
}