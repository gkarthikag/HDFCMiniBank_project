package com.hdfc.minibank.exceptions;

/**
 * Custom checked exception for business-rule violations.
 * Why checked? We WANT callers to consciously handle insufficient balance.
 * Demonstrates custom exceptions and exception propagation.
 */
public class InsufficientBalanceException extends Exception {
    public InsufficientBalanceException(String message) {
        super(message);
    }
}
