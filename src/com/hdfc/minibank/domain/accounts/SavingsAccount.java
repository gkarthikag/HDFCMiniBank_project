package com.hdfc.minibank.domain.accounts;

import com.hdfc.minibank.domain.enums.AccountType;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * SavingsAccount:
 * - Interest rate: 4.5%
 * - Minimum balance: 1000
 * Demonstrates inheritance and polymorphism (overrides business rules).
 */
public class SavingsAccount extends Account {

    private static final BigDecimal INTEREST_RATE = new BigDecimal("0.045"); // 4.5%
    private static final BigDecimal MIN_BALANCE = new BigDecimal("1000.00");

    public SavingsAccount(String accountNo, String customerId, BigDecimal openingBalance) {
        super(accountNo, customerId, openingBalance, AccountType.SAVINGS);
    }

    @Override
    public BigDecimal calculateInterest() {
        // business logic differs per account type => polymorphism
        return getBalance().multiply(INTEREST_RATE).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal minBalance() {
        return MIN_BALANCE;
    }
}
