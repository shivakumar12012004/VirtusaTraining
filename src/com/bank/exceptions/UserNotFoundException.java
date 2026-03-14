package com.bank.exceptions;

/**
 * Thrown when a lookup or login is attempted for a username that doesn't exist.
 */
public class UserNotFoundException extends Exception {
    public UserNotFoundException(String username) {
        super("No account found for username: " + username);
    }
}