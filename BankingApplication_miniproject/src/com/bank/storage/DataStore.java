package com.bank.storage;

import com.bank.models.User;
import java.io.Serializable;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;


public class DataStore implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Map<String, User> users = new HashMap<>();

    private int userIdCounter = 1;

    // ── User management 

    public void addUser(User user) {
        users.put(user.getUsername().toLowerCase(), user);
    }

    public User getUser(String username) {
        return users.get(username.toLowerCase());
    }

    public boolean userExists(String username) {
        return users.containsKey(username.toLowerCase());
    }

    public Collection<User> getAllUsers() {
        return users.values();
    }

    public int getTotalUsers() {
        return users.size();
    }

    // ── ID generation 
    public synchronized String generateUserId() {
        return String.format("USR%05d", userIdCounter++);
    }

   
    public synchronized String generateAccountNumber() {
        return String.format("ACC%05d", userIdCounter++);
    }
}