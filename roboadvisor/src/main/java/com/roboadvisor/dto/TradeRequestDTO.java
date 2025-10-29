// dto/TradeRequestDTO.java
package com.roboadvisor.dto;

import com.roboadvisor.entity.Trade;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class TradeRequestDTO {
    private String symbol;
    private Trade.TradeAction action;
    private BigDecimal quantity;
    private BigDecimal price;
}