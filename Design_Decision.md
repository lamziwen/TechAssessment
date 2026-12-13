
# Design Decisions Summary

## 1. Buy and Sell Logic

The implementation supports two trading pairs:
- BTCUSDT
- ETHUSDT

**BUY**
- Uses the latest ask price.
- Checks whether the user has enough USDT to complete the trade.
- Deducts the required USDT from the user's wallet.
- Adds the purchased cryptocurrency to the user's wallet.
- Inserts a new wallet record if the user does not already have one for that cryptocurrency.

**SELL**
- Uses the latest bid price.
- Checks whether the user has enough cryptocurrency to sell.
- Deducts the sold cryptocurrency from the user's wallet.
- Credits the equivalent amount in USDT to the user's wallet.

## 2. Transaction Management

`@Transactional` is used during trade execution. If something goes wrong while updating the wallets, the changes made earlier in the same trade will be rolled back. This prevents situations where one wallet is updated but the other is not.

## 3. Input Validation

The API checks the following before executing a trade:
- User ID must be provided and valid.
- Trade type must be specified (BUY or SELL).
- Trading pair must be provided.
- Quantity must be greater than zero.
- User must exist in the database.

## 4. API Responses

A successful trade returns HTTP 200 OK with the following information:
- User ID
- Trade type
- Trading pair
- Quantity
- Execution price
- Total transaction amount
- Trade execution time in UTC

**Potential Improvement**
Errors can be returned with an appropriate HTTP status code and a message describing the issue.

## 5. Wallet Balance Management

Wallet balances are managed using SQL operations.

- Existing wallet balances are updated when a user already has a wallet for the cryptocurrency.
- A new wallet record is inserted if the user does not have an existing record for that cryptocurrency.
- Trades are rejected if the user does not have enough balance.

## 6. Audit Trail and Logging

Wallet balance changes are assumed to be tracked at the database level using triggers.

The audit records can include:
- User ID
- Cryptocurrency symbol
- Previous balance
- New balance
- Action (INSERT or UPDATE)
- Timestamp in UTC

**Potential Improvement at Application Level Logging**

Application-level logging can also be introduced using logger to keep track of API activity and saved to a file in a VM or a database table.

Some useful events to record include:
- Incoming API requests.
- Successfully completed trades.
- Failed trade attempts, such as insufficient balance.
- Invalid API requests.
- Unexpected application or database errors.


## 7. Assumptions

- Users already have an existing wallet account.
- Only BTCUSDT and ETHUSDT trading pairs are supported.
- USDT is used as the quote currency.
- Trading prices are retrieved from the latest available cryptocurrency price records.
- BUY transactions use the ask price.
- SELL transactions use the bid price.
- `BigDecimal` is used for wallet balances and transaction amounts to maintain decimal precision.
- All trade execution timestamps use UTC.