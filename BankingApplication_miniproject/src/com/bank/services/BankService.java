package com.bank.services;

import com.bank.exceptions.InsufficientFundsException;
import com.bank.exceptions.InvalidAmountException;
import com.bank.exceptions.UserNotFoundException;
import com.bank.logger.TransactionLogger;
import com.bank.models.Account;
import com.bank.models.Transaction;
import com.bank.models.User;
import com.bank.storage.DataStore;


public class BankService {

    private final DataStore         dataStore;
    private final TransactionLogger logger;

    public BankService(DataStore dataStore, TransactionLogger logger) {
        this.dataStore = dataStore;
        this.logger    = logger;
    }

    // ── Deposit 
    public void deposit(User user, double amount)
            throws InvalidAmountException {

        validateAmount(amount);

        Account account = user.getAccount();
        account.credit(amount, "Cash deposit");

        // Log the transaction that was just added to the front of the LinkedList
        Transaction latest = account.getTransactionHistory().getFirst();
        logger.log(user.getUsername(), account.getAccountNumber(), latest);

        System.out.printf("%n  [✔] Rs. %.2f deposited successfully.%n", amount);
        System.out.printf("      New balance: Rs. %.2f%n", account.getBalance());
    }

    // ── Withdrawal 
    public void withdraw(User user, double amount)
            throws InvalidAmountException, InsufficientFundsException {

        validateAmount(amount);

        Account account = user.getAccount();

        if (account.getBalance() < amount) {
            double shortfall = amount - account.getBalance();
            throw new InsufficientFundsException(shortfall);
        }

        account.debit(amount, "Cash withdrawal");

        Transaction latest = account.getTransactionHistory().getFirst();
        logger.log(user.getUsername(), account.getAccountNumber(), latest);

        System.out.printf("%n  [✔] Rs. %.2f withdrawn successfully.%n", amount);
        System.out.printf("      New balance: Rs. %.2f%n", account.getBalance());
    }

    // ── Transfer 

   
    public void transfer(User sender, String recipientUsername, double amount)
            throws InvalidAmountException, UserNotFoundException, InsufficientFundsException {

        validateAmount(amount);

        // Make sure the recipient actually exists before doing anything with money
        User recipient = dataStore.getUser(recipientUsername);
        if (recipient == null) {
            throw new UserNotFoundException(recipientUsername);
        }

        if (sender.getUsername().equalsIgnoreCase(recipientUsername)) {
            throw new InvalidAmountException("You cannot transfer money to yourself.");
        }

        Account senderAcc    = sender.getAccount();
        Account recipientAcc = recipient.getAccount();

        // Determine lock order — always lock the account with the smaller account number first
        Account firstLock  = senderAcc.getAccountNumber().compareTo(recipientAcc.getAccountNumber()) < 0
                             ? senderAcc : recipientAcc;
        Account secondLock = (firstLock == senderAcc) ? recipientAcc : senderAcc;

        synchronized (firstLock) {
            synchronized (secondLock) {

                // Check funds inside the lock so balance can't change between check and debit
                if (senderAcc.getBalance() < amount) {
                    throw new InsufficientFundsException(amount - senderAcc.getBalance());
                }

                senderAcc.debitTransfer(amount, recipient.getUsername());
                recipientAcc.creditTransfer(amount, sender.getUsername());
            }
        }

        // Log both sides of the transfer
        Transaction sentTxn     = senderAcc.getTransactionHistory().getFirst();
        Transaction receivedTxn = recipientAcc.getTransactionHistory().getFirst();
        logger.log(sender.getUsername(),    senderAcc.getAccountNumber(),    sentTxn);
        logger.log(recipient.getUsername(), recipientAcc.getAccountNumber(), receivedTxn);

        System.out.printf("%n  [✔] Rs. %.2f transferred to %s successfully.%n", amount, recipientUsername);
        System.out.printf("      Your new balance: Rs. %.2f%n", senderAcc.getBalance());
    }

    // ── Balance 

    public void showBalance(User user) {
        System.out.printf("%n  Account  : %s%n", user.getAccount().getAccountNumber());
        System.out.printf("  Balance  : Rs. %.2f%n", user.getAccount().getBalance());
    }

    // ── Statement 

    public void showMiniStatement(User user) {
        System.out.println(user.getAccount().getMiniStatement(5));
    }

    public void showFullStatement(User user) {
        System.out.println(user.getAccount().getFullStatement());
    }

    // ── Validation 

    private void validateAmount(double amount) throws InvalidAmountException {
        if (amount <= 0) {
            throw new InvalidAmountException("Amount must be greater than zero. You entered: " + amount);
        }
    }
}