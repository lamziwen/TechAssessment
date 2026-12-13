package com.aquariux.technical.assessment.trade.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Select;


import java.math.BigDecimal;

@Mapper
public interface TradeMapper {
    
    // TODO: What database operations do you need for trading?
    // Feel free to add multiple methods, complex queries, or additional mapper interfaces as needed

    // I noticed there is no audit table in the DB. I assume there is one existing for each table and this will be handled using Triggers
    // The assumption is that the audit will include the timestamp and the key information (such as User ID, Name, Quantity etc etc)

    //Deduct USDT
    @Update("""
        UPDATE user_wallets
        SET balance = balance - #{amount}
        WHERE user_id = #{userId}
        AND symbol_id = (SELECT id FROM symbols WHERE symbol = 'USDT')
        """)
    int deductUSDT(Long userId, BigDecimal amount);

    // Add new amount
    @Update("""
        UPDATE user_wallets
        SET balance = balance + #{amount}
        WHERE user_id = #{userId}
        AND symbol_id = (SELECT id FROM symbols WHERE symbol = #{symbol})
        """)
    int updateCrypto(Long userId, String symbol, BigDecimal amount);

    @Insert("""
        INSERT INTO user_wallets (user_id, symbol_id, balance)
        VALUES (
            #{userId},
            (SELECT id FROM symbols WHERE symbol = #{symbol}),#{amount})
        """)
    int addCrypto(Long userId, String symbol, BigDecimal amount);

    @Update("""
        UPDATE user_wallets
        SET balance = balance - #{amount}
        WHERE user_id = #{userId}
        AND symbol_id = (SELECT id FROM symbols WHERE symbol = #{symbol})
        """)
    int deductCrypto(Long userId, String symbol, BigDecimal amount);

    //This mapper is added here because I dont see a separate mapper to check User exists in the DB
    // Will shift if needed

    @Select("""
        SELECT Count(1) FROM users WHERE id = #{userId}
        """)
    int checkUserExists(Long userId);
}