package com.bank.exceptions;

/**
 * Thrown when someone tries to register with a username that's already taken.
 */
public class DuplicateUserException extends Exception {
    public DuplicateUserException(String username) {
        super("An account with username '" + username + "' already exists.");
    }
}