package com.hdfc.minibank.domain.accounts;

import com.hdfc.minibank.domain.enums.AccountType;

import java.math.BigDecimal;

/**
 * CurrentAccount:
 * - Interest rate: 0%
 * - Minimum balance: 0
 * Demonstrates inheritance with different rules.
 */
public class CurrentAccount extends Account {

    private static final BigDecimal MIN_BALANCE = new BigDecimal("0.00");

    public CurrentAccount(String accountNo, String customerId, BigDecimal openingBalance) {
        super(accountNo, customerId, openingBalance, AccountType.CURRENT);
    }

    @Override
    public BigDecimal calculateInterest() {
        return BigDecimal.ZERO.setScale(2);
    }

    @Override
    public BigDecimal minBalance() {
        return MIN_BALANCE;
    }
}
