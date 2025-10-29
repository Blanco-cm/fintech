// dto/TradeDTO.java
package com.roboadvisor.dto;

import com.roboadvisor.entity.Trade;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TradeDTO {
    private String id;
    private String userId;
    private String symbol;
    private String assetName;
    private Trade.TradeAction action;
    private BigDecimal quantity;
    private BigDecimal price;
    private BigDecimal totalAmount;
    private Trade.TradeStatus status;
    private String orderId;
    private String rejectionReason;
    private Trade.BehavioralContext behavioralContext;
    private String riskAssessment;
    private Boolean aiApproved;
    private LocalDateTime createdAt;

    public static TradeDTO fromEntity(Trade trade) {
        TradeDTO dto = new TradeDTO();
        dto.setId(trade.getId());
        dto.setUserId(trade.getUser().getId());
        dto.setSymbol(trade.getSymbol());
        dto.setAssetName(trade.getAssetName());
        dto.setAction(trade.getAction());
        dto.setQuantity(trade.getQuantity());
        dto.setPrice(trade.getPrice());
        dto.setTotalAmount(trade.getTotalAmount());
        dto.setStatus(trade.getStatus());
        dto.setOrderId(trade.getOrderId());
        dto.setRejectionReason(trade.getRejectionReason());
        dto.setBehavioralContext(trade.getBehavioralContext());
        dto.setRiskAssessment(trade.getRiskAssessment());
        dto.setAiApproved(trade.getAiApproved());
        dto.setCreatedAt(trade.getCreatedAt());
        return dto;
    }
}