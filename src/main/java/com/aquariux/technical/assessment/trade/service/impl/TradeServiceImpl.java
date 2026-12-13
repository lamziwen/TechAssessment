package com.aquariux.technical.assessment.trade.service.impl;

import com.aquariux.technical.assessment.trade.dto.internal.UserWalletDto;
import com.aquariux.technical.assessment.trade.dto.request.TradeRequest;
import com.aquariux.technical.assessment.trade.dto.response.TradeResponse;
import com.aquariux.technical.assessment.trade.dto.response.WalletBalanceResponse;
import com.aquariux.technical.assessment.trade.entity.CryptoPrice;
import com.aquariux.technical.assessment.trade.entity.UserWallet;
import com.aquariux.technical.assessment.trade.enums.TradeType;
import com.aquariux.technical.assessment.trade.mapper.CryptoPairMapper;
import com.aquariux.technical.assessment.trade.mapper.TradeMapper;
import com.aquariux.technical.assessment.trade.mapper.UserWalletMapper;
import com.aquariux.technical.assessment.trade.service.TradeServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aquariux.technical.assessment.trade.service.WalletServiceInterface;
import com.aquariux.technical.assessment.trade.dto.response.WalletBalanceResponse;
import com.aquariux.technical.assessment.trade.enums.TradeType;
import com.aquariux.technical.assessment.trade.mapper.CryptoPriceMapper;
import com.aquariux.technical.assessment.trade.entity.CryptoPrice;

import java.math.BigDecimal;
import java.util.List;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Service
@RequiredArgsConstructor

//Needed to rollback!!!
@Transactional(rollbackFor = Exception.class)
public class TradeServiceImpl implements TradeServiceInterface {

    private final TradeMapper tradeMapper;
    // Add additional beans here if needed for your implementation
    private final WalletServiceInterface walletService;
    private final CryptoPriceMapper cryptoPriceMapper;

    @Override
    public TradeResponse executeTrade(TradeRequest tradeRequest) {
        // TODO: Implement the core trading engine
        // What should happen when a user executes a trade?


        // Key Component
        // Check User has available balance and if the User exists
        // Throw error if trade type is neither buy or sell
        // Sell check if user has enough balance before buying

        int userExists = tradeMapper.checkUserExists(tradeRequest.getUserId());
        if (userExists == 0) {
            throw new RuntimeException("Unable to proceed with Trading. User not found");
        }

        // Get wallet Information
        List<WalletBalanceResponse> wallets = walletService.getUserWalletBalances(tradeRequest.getUserId());

        String cryptoSymbol = tradeRequest.getPairName().replace("USDT", "");
        String commonSymbol = "USDT";

        if (tradeRequest.getTradeType() == TradeType.BUY) {
            // Buy check if users has enough USDT
            BigDecimal currentBalanceUSDT = BigDecimal.ZERO;
            for (WalletBalanceResponse wallet : wallets) {
                if ("USDT".equals(wallet.getSymbol())) {
                    currentBalanceUSDT = wallet.getBalance();
                    break;
                }
            }
            CryptoPrice currentCryptoPrice = null;
            List<CryptoPrice> prices = cryptoPriceMapper.findLatestPrices();
            for (CryptoPrice price : prices) {
                if (price.getPairName().equals(tradeRequest.getPairName())) {
                    currentCryptoPrice = price;
                    break;
                }
            }
            BigDecimal askPrice = currentCryptoPrice.getAskPrice();
            BigDecimal totalCost = askPrice.multiply(tradeRequest.getQuantity());

            if (currentBalanceUSDT == null || currentBalanceUSDT.compareTo(totalCost) <= 0){
                // Actual Error to use
                //throw new IllegalArgumentException("Insufficient balance");

                //For debugging
                throw new RuntimeException("Insufficient USDT balance. Current balance: " + currentBalanceUSDT);
            }

            //Do actual operations to Database
            // Deduct USDT first, then add in
            int updated = tradeMapper.deductUSDT(tradeRequest.getUserId(),totalCost);

            if (updated == 0) {
                throw new RuntimeException("Failed to deduct USDT balance");
            }
            // Add purchased crypto to user wallet
            // Use Update first, if no row return means need to insert.
            int added = tradeMapper.updateCrypto(tradeRequest.getUserId(), cryptoSymbol, tradeRequest.getQuantity());

            if (added == 0) {
                added = tradeMapper.addCrypto(tradeRequest.getUserId(),cryptoSymbol,tradeRequest.getQuantity());
            }

            if (added == 0) {
                //throw new RuntimeException("Failed to update new currency wallet");

                //Debug
                throw new RuntimeException("Failed to update crypto wallet. User ID: " + tradeRequest.getUserId() + ", Symbol: " + cryptoSymbol);
            }

            // Return 200 okay with key details
            TradeResponse response = new TradeResponse();
            response.setUserId(tradeRequest.getUserId());
            response.setTradeType(tradeRequest.getTradeType().name());
            response.setPairName(tradeRequest.getPairName());
            response.setQuantity(tradeRequest.getQuantity());
            response.setPrice(askPrice);
            response.setTotalAmount(totalCost);
            //Should i use Local or UTC? Would stick to UTC since it is easier to calculate and understand
            response.setTradeTime(LocalDateTime.now(ZoneId.of("UTC")));

            return response;
        }
        else if (tradeRequest.getTradeType() == TradeType.SELL) {

            BigDecimal currentBalanceSymbol = BigDecimal.ZERO;
            for (WalletBalanceResponse wallet : wallets) {
                if (cryptoSymbol.equals(wallet.getSymbol())) {
                    currentBalanceSymbol = wallet.getBalance();
                    break;
                }
            }

            //Get Sell Price
            CryptoPrice currentCryptoPrice = null;
            List<CryptoPrice> prices = cryptoPriceMapper.findLatestPrices();
            for (CryptoPrice price : prices) {
                if (price.getPairName().equals(tradeRequest.getPairName())) {
                    currentCryptoPrice = price;
                    break;
                }
            }
            BigDecimal sellPrice = currentCryptoPrice.getBidPrice();
            BigDecimal totalSellCost = sellPrice.multiply(tradeRequest.getQuantity());

            if (currentBalanceSymbol == null || currentBalanceSymbol.compareTo(tradeRequest.getQuantity()) < 0) {
                //For debugging
                throw new RuntimeException("Insufficient " + cryptoSymbol + " balance. Current balance: " + currentBalanceSymbol);
            }


            //Do actual operations to Database
            // Deduct Symbol first

            int updated = tradeMapper.deductCrypto(tradeRequest.getUserId(),cryptoSymbol,tradeRequest.getQuantity());

            if (updated == 0) {
                throw new RuntimeException("Failed to deduct " + cryptoSymbol + " balance");
            }
            // Add purchased USDT to user wallet
            // Use Update first, if no row return means need to insert.
            int added = tradeMapper.updateCrypto(tradeRequest.getUserId(), commonSymbol, totalSellCost);

            if (added == 0) {
                added = tradeMapper.addCrypto(tradeRequest.getUserId(),commonSymbol, totalSellCost);
            }

            if (added == 0) {
                throw new RuntimeException("Failed to update crypto wallet. User ID: " + tradeRequest.getUserId() + ", Symbol: " + commonSymbol);
            }

            // Return 200 okay with key details
            TradeResponse response = new TradeResponse();
            response.setUserId(tradeRequest.getUserId());
            response.setTradeType(tradeRequest.getTradeType().name());
            response.setPairName(tradeRequest.getPairName());
            response.setQuantity(tradeRequest.getQuantity());
            response.setPrice(sellPrice);
            response.setTotalAmount(totalSellCost);
            response.setTradeTime(LocalDateTime.now(ZoneId.of("UTC")));
            return response;
        } else {
            throw new IllegalArgumentException("Invalid trade type");
        }
        //throw new UnsupportedOperationException("Trade execution logic to be implemented");
    }
}