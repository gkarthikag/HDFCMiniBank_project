package com.hdfc.minibank.domain;

import com.hdfc.minibank.domain.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Transaction entity
 *
 * Concepts:
 * - Immutability: all fields are final => thread-safe reads.
 * - Date/Time API: LocalDateTime timestamp.
 * - equals/hashCode for use in collections.
 */
public class Transaction {

    private final String id; // UUID
    private final String accountNo;
    private final TransactionType type;
    private final BigDecimal amount;
    private final LocalDateTime timestamp;
    private final String relatedAccount; // for Transfers: the counterparty account

    public Transaction(String accountNo, TransactionType type, BigDecimal amount, String relatedAccount) {
        this.id = UUID.randomUUID().toString();
        this.accountNo = accountNo;
        this.type = type;
        this.amount = amount;
        this.timestamp = LocalDateTime.now();
        this.relatedAccount = relatedAccount;
    }

    public String getId() { return id; }
    public String getAccountNo() { return accountNo; }
    public TransactionType getType() { return type; }
    public BigDecimal getAmount() { return amount; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getRelatedAccount() { return relatedAccount; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Transaction)) return false;
        Transaction that = (Transaction) o;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        String base = type.getDisplayName() + " - " + amount + " at " + timestamp;
        if (relatedAccount != null) {
            base += " (rel: " + relatedAccount + ")";
        }
        return base;
    }
}
