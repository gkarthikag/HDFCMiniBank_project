package com.hdfc.minibank.exceptions;

/**
 * Thrown when an account lookup fails or an operation
 * is attempted on a non-existent account.
 */
public class InvalidAccountException extends Exception {
    public InvalidAccountException(String message) {
        super(message);
    }
}
