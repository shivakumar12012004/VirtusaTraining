package com.bank.models;

import java.io.Serializable;
import java.util.LinkedList;

/**
 * Holds the financial data for one user: their account number, balance,
 * and the history of every transaction they have made.
 *
 * LinkedList is used for transaction history because we always add to the
 * front (newest first) and only ever read top-to-bottom — no random access
 * needed, so LinkedList is a better fit than ArrayList here.
 */
public class Account implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String accountNumber;
    private double balance;

    // Newest transaction is always at index 0 (addFirst)
    private final LinkedList<Transaction> transactionHistory;

    public Account(String accountNumber, double openingBalance) {
        this.accountNumber      = accountNumber;
        this.balance            = openingBalance;
        this.transactionHistory = new LinkedList<>();
    }

    // ── Core operations ───────────────────────────────────────────────────────

    /**
     * Adds money to the account and records the transaction.
     * Called by BankService — never call directly from the UI.
     */
    public synchronized void credit(double amount, String description) {
        balance += amount;
        Transaction txn = new Transaction(Transaction.Type.DEPOSIT, amount, balance, description);
        transactionHistory.addFirst(txn);
    }

    public synchronized void debit(double amount, String description) {
        balance -= amount;
        Transaction txn = new Transaction(Transaction.Type.WITHDRAWAL, amount, balance, description);
        transactionHistory.addFirst(txn);
    }

   
    public synchronized void creditTransfer(double amount, String fromUser) {
        balance += amount;
        Transaction txn = new Transaction(
                Transaction.Type.TRANSFER_IN, amount, balance,
                "Transfer received from " + fromUser);
        transactionHistory.addFirst(txn);
    }

    public synchronized void debitTransfer(double amount, String toUser) {
        balance -= amount;
        Transaction txn = new Transaction(
                Transaction.Type.TRANSFER_OUT, amount, balance,
                "Transfer sent to " + toUser);
        transactionHistory.addFirst(txn);
    }

    // ── Statement 
    public String getMiniStatement(int numberOfTransactions) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n  ── Last ").append(numberOfTransactions).append(" Transactions ──\n");

        if (transactionHistory.isEmpty()) {
            sb.append("  No transactions yet.\n");
            return sb.toString();
        }

        int count = 0;
        for (Transaction txn : transactionHistory) {
            if (count >= numberOfTransactions) break;
            sb.append("  ").append(txn).append("\n");
            count++;
        }
        return sb.toString();
    }

    
    public String getFullStatement() {
        return getMiniStatement(transactionHistory.size());
    }

    // ── Getters 

    public String getAccountNumber() { return accountNumber; }

    public synchronized double getBalance() { return balance; }

    public LinkedList<Transaction> getTransactionHistory() {
        return transactionHistory;
    }

    
    public int getHighestTransactionCounterValue() {
        if (transactionHistory.isEmpty()) return 0;
        // The oldest transaction (tail) has the lowest ID number
        String oldestId = transactionHistory.getLast().getTransactionId();
        try {
            return Integer.parseInt(oldestId.replace("TXN", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}