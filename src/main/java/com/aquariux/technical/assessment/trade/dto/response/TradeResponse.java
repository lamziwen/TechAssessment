package com.aquariux.technical.assessment.trade.dto.response;

import lombok.Data;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.math.BigDecimal;

@Data
public class TradeResponse {
    // TODO: What should you return after a trade is executed?
    private Long userId;
    private String tradeType;
    private String pairName;
    private BigDecimal quantity;
    private BigDecimal price;
    private BigDecimal totalAmount;
    private LocalDateTime tradeTime;

}