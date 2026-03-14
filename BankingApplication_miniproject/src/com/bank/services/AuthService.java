package com.bank.services;

import com.bank.exceptions.DuplicateUserException;
import com.bank.exceptions.UserNotFoundException;
import com.bank.logger.TransactionLogger;
import com.bank.models.Account;
import com.bank.models.User;
import com.bank.storage.DataStore;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class AuthService {

    private final DataStore dataStore;
    private final TransactionLogger logger;

    public AuthService(DataStore dataStore, TransactionLogger logger) {
        this.dataStore = dataStore;
        this.logger    = logger;
    }

    // ── Registration 
    public User register(String username, String plainPassword, double openingBalance)
            throws DuplicateUserException {

        // Reject duplicate usernames early so we don't waste work
        if (dataStore.userExists(username)) {
            throw new DuplicateUserException(username);
        }

        String userId        = dataStore.generateUserId();
        String accountNumber = dataStore.generateAccountNumber();
        String passwordHash  = hashPassword(plainPassword);

        Account account = new Account(accountNumber, openingBalance);
        User    user    = new User(userId, username, passwordHash, account);

        dataStore.addUser(user);
        logger.logEvent("NEW REGISTRATION | User: " + username + " | ID: " + userId
                        + " | Account: " + accountNumber);

        return user;
    }

    // ── Login 
    public User login(String username, String plainPassword)
            throws UserNotFoundException {

        User user = dataStore.getUser(username);
        if (user == null) {
            throw new UserNotFoundException(username);
        }

        if (!user.getPasswordHash().equals(hashPassword(plainPassword))) {
            logger.logEvent("FAILED LOGIN    | User: " + username + " (wrong password)");
            throw new SecurityException("Incorrect password. Please try again.");
        }

        logger.logEvent("LOGIN           | User: " + username);
        return user;
    }

    // ── Password hashing 
    private String hashPassword(String plainPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes     = digest.digest(plainPassword.getBytes());

            // Convert the raw byte array to a hex string
            StringBuilder hex = new StringBuilder();
            for (byte b : hashBytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();

        } catch (NoSuchAlgorithmException e) {
            // SHA-256 is guaranteed to exist in every JVM — this never fires
            throw new RuntimeException("SHA-256 not available on this JVM", e);
        }
    }
}