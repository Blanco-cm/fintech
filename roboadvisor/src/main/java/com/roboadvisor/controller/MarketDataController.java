// controller/MarketDataController.java
package com.roboadvisor.controller;

import com.roboadvisor.dto.ApiResponse;
import com.roboadvisor.entity.MarketData;
import com.roboadvisor.service.MarketDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/market")
@RequiredArgsConstructor
public class MarketDataController {
    private final MarketDataService marketDataService;

    @GetMapping("/symbol/{symbol}")
    public ResponseEntity<ApiResponse<MarketData>> getMarketData(@PathVariable String symbol) {
        MarketData marketData = marketDataService.getMarketData(symbol)
                .orElseThrow(() -> new IllegalArgumentException("Symbol not found: " + symbol));
        return ResponseEntity.ok(ApiResponse.success(marketData));
    }

    @GetMapping("/symbols")
    public ResponseEntity<ApiResponse<List<MarketData>>> getMarketDataMultiple(@RequestParam List<String> symbols) {
        List<MarketData> marketData = marketDataService.getMarketData(symbols);
        return ResponseEntity.ok(ApiResponse.success(marketData));
    }
}