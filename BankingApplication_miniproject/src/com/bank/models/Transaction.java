package com.bank.models;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction implements Serializable {

    private static final long serialVersionUID = 1L;

    // Simple counter to give each transaction a readable ID like TXN00001
    private static int counter = 1;

    public enum Type {
        DEPOSIT, WITHDRAWAL, TRANSFER_IN, TRANSFER_OUT
    }

    private final String transactionId;
    private final Type type;
    private final double amount;
    private final double balanceAfter;
    private final String description;
    private final LocalDateTime timestamp;

    public Transaction(Type type, double amount, double balanceAfter, String description) {
        // Pad the counter so IDs look clean: TXN00001, TXN00002, etc.
        this.transactionId = String.format("TXN%05d", counter++);
        this.type         = type;
        this.amount       = amount;
        this.balanceAfter = balanceAfter;
        this.description  = description;
        this.timestamp    = LocalDateTime.now();
    }

    // ── Getters 

    public String      getTransactionId() { return transactionId; }
    public Type        getType()          { return type; }
    public double      getAmount()        { return amount; }
    public double      getBalanceAfter()  { return balanceAfter; }
    public String      getDescription()   { return description; }
    public LocalDateTime getTimestamp()   { return timestamp; }

    
    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        StringBuilder sb = new StringBuilder();
        sb.append("[").append(timestamp.format(fmt)).append("] ");
        sb.append(String.format("%-14s", transactionId)).append(" | ");
        sb.append(String.format("%-14s", type)).append(" | ");
        sb.append(String.format("Rs. %10.2f", amount)).append(" | ");
        sb.append(String.format("Bal: Rs. %10.2f", balanceAfter)).append(" | ");
        sb.append(description);
        return sb.toString();
    }

    
    public static void setCounter(int value) {
        counter = value;
    }

    public static int getCounter() {
        return counter;
    }
}