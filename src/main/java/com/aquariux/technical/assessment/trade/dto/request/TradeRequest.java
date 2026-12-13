package com.aquariux.technical.assessment.trade.dto.request;

import com.aquariux.technical.assessment.trade.enums.TradeType;
import lombok.Data;

//Added by Zi Wen
// Added in type of crypto to buy and quantity
// Noticed quantity will be in decimal since DB uses Decimal

import java.math.BigDecimal;
@Data
public class TradeRequest {
    private Long userId;
    private TradeType tradeType;
    private String pairName;
    private BigDecimal quantity;

    // TODO: What information do you need to execute a trade?

}