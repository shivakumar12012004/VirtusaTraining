package com.bank.models;

import java.io.Serializable;

public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String userId;
    private final String username;
    private String passwordHash;   // We never store plain-text passwords
    private final Account account;

    public User(String userId, String username, String passwordHash, Account account) {
        this.userId       = userId;
        this.username     = username;
        this.passwordHash = passwordHash;
        this.account      = account;
    }

    // ── Getters / Setters 

    public String  getUserId()      { return userId; }
    public String  getUsername()    { return username; }
    public String  getPasswordHash(){ return passwordHash; }
    public Account getAccount()     { return account; }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("User ID  : ").append(userId).append("\n");
        sb.append("Username : ").append(username).append("\n");
        sb.append("Account  : ").append(account.getAccountNumber()).append("\n");
        sb.append(String.format("Balance  : Rs. %.2f", account.getBalance())).append("\n");
        return sb.toString();
    }
}