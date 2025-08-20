package com.hdfc.minibank.domain.accounts;

import com.hdfc.minibank.domain.enums.AccountType;
import com.hdfc.minibank.exceptions.InsufficientBalanceException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Abstract Account class
 *
 * Concepts demonstrated:
 * - Abstraction: declares common state/behavior for all accounts.
 * - Inheritance: specialized accounts extend this class.
 * - Encapsulation: state is private/protected; access via methods.
 * - Thread safety: deposit/withdraw are synchronized.
 * - BigDecimal for money to avoid floating-point errors.
 */

public abstract class Account {

    protected final String accountNo;     // e.g., A000001
    protected final String customerId;    // owner (foreign key to Customer.id)
    protected BigDecimal balance;         // mutable, guarded by synchronized methods
    protected final AccountType accountType;

    protected Account(String accountNo, String customerId, BigDecimal openingBalance, AccountType type) {
        if (accountNo == null || accountNo.isBlank()) throw new IllegalArgumentException("accountNo required");
        if (customerId == null || customerId.isBlank()) throw new IllegalArgumentException("customerId required");
        if (openingBalance == null) throw new IllegalArgumentException("openingBalance required");
        if (type == null) throw new IllegalArgumentException("accountType required");

        this.accountNo = accountNo;
        this.customerId = customerId;
        this.balance = openingBalance.setScale(2, RoundingMode.HALF_UP);
        this.accountType = type;
    }

    public String getAccountNo() { return accountNo; }
    public String getCustomerId() { return customerId; }
    public AccountType getAccountType() { return accountType; }

    public synchronized BigDecimal getBalance() {
        return balance; // reading a reference is atomic; synchronized for visibility
    }

    // Template method: common validation + update; subclasses only define rules (min balance etc.)
    public synchronized void deposit(BigDecimal amount) {
        requirePositive(amount);
        this.balance = this.balance.add(amount);
    }

    public synchronized void withdraw(BigDecimal amount) throws InsufficientBalanceException {
        requirePositive(amount);
        if (!canWithdraw(amount)) {
            throw new InsufficientBalanceException("Cannot withdraw " + amount + " from " + accountNo +
                    ". Minimum required balance: " + minBalance() + ", current: " + balance);
        }
        this.balance = this.balance.subtract(amount);
    }

    // Hook methods for specialization
    public abstract BigDecimal calculateInterest(); // polymorphic: differs by account type
    public abstract BigDecimal minBalance();

    // Default rule: cannot go below minBalance
    public boolean canWithdraw(BigDecimal amount) {
        BigDecimal remaining = balance.subtract(amount);
        return remaining.compareTo(minBalance()) >= 0;
    }

    protected void requirePositive(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
    }

    @Override
    public String toString() {
        return accountType.getDisplayName() + "{" +
                "accountNo='" + accountNo + " " +
                ", customerId='" + customerId + " " +
                ", balance=" + balance +
                '}';
    }

    // Equality based on immutable accountNo
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Account)) return false;
        Account account = (Account) o;
        return accountNo.equals(account.accountNo);
    }

    @Override
    public int hashCode() { return Objects.hash(accountNo); }
}
