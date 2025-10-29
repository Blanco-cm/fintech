// entity/Trade.java
package com.roboadvisor.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Data
@Entity
@Table(name = "trades")
@EqualsAndHashCode(callSuper = true)
public class Trade extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private String symbol;
    private String assetName;

    @Enumerated(EnumType.STRING)
    private TradeAction action = TradeAction.BUY;

    private BigDecimal quantity = BigDecimal.ZERO;
    private BigDecimal price = BigDecimal.ZERO;
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    private TradeStatus status = TradeStatus.PENDING;

    private String orderId;
    private String rejectionReason;

    @Enumerated(EnumType.STRING)
    private BehavioralContext behavioralContext = BehavioralContext.NORMAL;

    private String riskAssessment = "MEDIUM";
    private Boolean aiApproved = false;

    public enum TradeAction {
        BUY, SELL
    }

    public enum TradeStatus {
        PENDING, EXECUTED, REJECTED, CANCELLED
    }

    public enum BehavioralContext {
        NORMAL,
        PANIC_SELLING,
        OVERTRADING,
        HERDING,
        EMOTIONAL
    }

    public Trade() {
        // Default constructor with initialized values
    }
}