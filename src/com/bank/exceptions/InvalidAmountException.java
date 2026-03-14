package com.bank.exceptions;

/**
 * Thrown when the user enters a zero, negative, or non-numeric amount.
 */
public class InvalidAmountException extends Exception {
    public InvalidAmountException(String message) {
        super(message);
    }
}