// controller/TradingController.java
package com.roboadvisor.controller;

import com.roboadvisor.dto.ApiResponse;
import com.roboadvisor.dto.TradeDTO;
import com.roboadvisor.dto.TradeRequestDTO;
import com.roboadvisor.entity.Trade;
import com.roboadvisor.entity.User;
import com.roboadvisor.service.TradingService;
import com.roboadvisor.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trading")
@RequiredArgsConstructor
public class TradingController {
    private final TradingService tradingService;
    private final UserService userService;

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<TradeDTO>>> getUserTrades(@PathVariable String userId) {
        List<TradeDTO> trades = tradingService.getUserTradeDTOs(userId);
        return ResponseEntity.ok(ApiResponse.success(trades));
    }

    @PostMapping("/execute/{userId}")
    public ResponseEntity<ApiResponse<TradeDTO>> executeTrade(
            @PathVariable String userId,
            @Valid @RequestBody TradeRequestDTO tradeRequest) {

        User user = userService.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Trade trade = tradingService.executeTrade(user, tradeRequest);
        TradeDTO tradeDTO = TradeDTO.fromEntity(trade);

        return ResponseEntity.ok(ApiResponse.success(tradeDTO, "Trade executed successfully"));
    }
}
