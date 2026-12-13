package com.aquariux.technical.assessment.trade.controller;

import com.aquariux.technical.assessment.trade.dto.request.TradeRequest;
import com.aquariux.technical.assessment.trade.dto.response.TradeResponse;
import com.aquariux.technical.assessment.trade.service.TradeServiceInterface;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;


@RestController
@RequestMapping("/api/trades")
@Tag(name = "Trade", description = "Trading operations")
@RequiredArgsConstructor
public class TradeController {

    private final TradeServiceInterface tradeService;
    // Add additional beans here if needed for your implementation

    @PostMapping(value = "/execute", produces = "application/json")
    @Operation(summary = "Execute trade", description = "Execute a buy or sell trade for cryptocurrency pairs")
    public ResponseEntity<TradeResponse> executeTrade(@RequestBody TradeRequest tradeRequest) {
        // TODO: How should a trading API endpoint behave?

        // Check fields to ensure trade can be conducted
        if (tradeRequest.getUserId() == null || tradeRequest.getUserId() <= 0) {
            throw new IllegalArgumentException("User ID is required");
        }

        if (tradeRequest.getTradeType() == null) {
            throw new IllegalArgumentException("Trade type is required");
        }

        if (tradeRequest.getPairName() == null || tradeRequest.getPairName().isBlank()) {
            throw new IllegalArgumentException("Trading pair is required");
        }

        if (tradeRequest.getQuantity() == null || tradeRequest.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }

        // Can further improve but throwing better error message information .e.g bad request for insufficient balance
        // Instead of only returning if 200
        return ResponseEntity.ok(tradeService.executeTrade(tradeRequest));
    }
}