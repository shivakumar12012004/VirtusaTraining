package com.bank.exceptions;

/**
 * Thrown when a withdrawal or transfer would push the balance below zero.
 */
public class InsufficientFundsException extends Exception {
    private final double shortfall;

    public InsufficientFundsException(double shortfall) {
        super(String.format("Insufficient funds. You are short by Rs. %.2f", shortfall));
        this.shortfall = shortfall;
    }

    public double getShortfall() { return shortfall; }
}