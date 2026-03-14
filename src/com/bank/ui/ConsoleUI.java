package com.bank.ui;

import com.bank.exceptions.*;
import com.bank.models.User;
import com.bank.services.AuthService;
import com.bank.services.BankService;
import com.bank.storage.DataStore;
import com.bank.storage.FileHandler;

import java.util.Scanner;

public class ConsoleUI {

    private final Scanner     scanner;
    private final AuthService authService;
    private final BankService bankService;
    private final DataStore   dataStore;

    private User loggedInUser = null; 
    public ConsoleUI(DataStore dataStore, AuthService authService, BankService bankService) {
        this.dataStore   = dataStore;
        this.authService = authService;
        this.bankService = bankService;
        this.scanner     = new Scanner(System.in);
    }

    // ── Entry point 

    public void start() {
        printBanner();
        boolean running = true;

        while (running) {
            if (loggedInUser == null) {
                running = showGuestMenu();
            } else {
                showBankingMenu();
            }
        }

        // Tidy shutdown
        System.out.println("\n  Saving your data...");
        FileHandler.saveData(dataStore);
        System.out.println("  Thank you for banking with us. Goodbye!\n");
        scanner.close();
    }

    // ── Before login menu 

    private boolean showGuestMenu() {
        printMenuHeader("WELCOME");
        System.out.println("  1. Register new account");
        System.out.println("  2. Login");
        System.out.println("  3. Exit");
        printSeparator();

        int choice = readInt("  Enter your choice: ");

        switch (choice) {
            case 1 -> handleRegister();
            case 2 -> handleLogin();
            case 3 -> { return false; }   
            default -> System.out.println("  [!] Please enter 1, 2, or 3.");
        }
        return true;
    }

    // ── After login menu

    private void showBankingMenu() {
        StringBuffer menu = new StringBuffer();
        menu.append("\n  Hello, ").append(loggedInUser.getUsername()).append("!\n");
        menu.append("  ─────────────────────────────────\n");
        menu.append("  1. Deposit\n");
        menu.append("  2. Withdraw\n");
        menu.append("  3. Transfer\n");
        menu.append("  4. Check Balance\n");
        menu.append("  5. Mini Statement (last 5)\n");
        menu.append("  6. Full Statement\n");
        menu.append("  7. Logout\n");
        menu.append("  ─────────────────────────────────");
        System.out.println(menu.toString());

        int choice = readInt("  Enter your choice: ");

        switch (choice) {
            case 1 -> handleDeposit();
            case 2 -> handleWithdraw();
            case 3 -> handleTransfer();
            case 4 -> bankService.showBalance(loggedInUser);
            case 5 -> bankService.showMiniStatement(loggedInUser);
            case 6 -> bankService.showFullStatement(loggedInUser);
            case 7 -> handleLogout();
            default -> System.out.println("  [!] Please enter a number from 1 to 7.");
        }
    }

    // ── Handlers 

    private void handleRegister() {
        System.out.println("\n  ── Create Account ──");
        String username = readString("  Choose a username     : ");
        String password = readString("  Choose a password     : ");
        double opening  = readDouble("  Opening deposit (Rs.) : ");

        if (opening < 0) {
            System.out.println("  [!] Opening balance cannot be negative.");
            return;
        }

        try {
            User newUser = authService.register(username, password, opening);
            System.out.println("\n  [✔] Account created successfully!");
            System.out.println("  Your user ID : " + newUser.getUserId());
            System.out.println("  Account No.  : " + newUser.getAccount().getAccountNumber());
            System.out.println("  You can now log in.");

            // Auto-save after every registration so the user's data is safe immediately
            FileHandler.saveData(dataStore);

        } catch (DuplicateUserException e) {
            System.out.println("  [!] " + e.getMessage());
        }
    }

    private void handleLogin() {
        System.out.println("\n  ── Login ──");
        String username = readString("  Username : ");
        String password = readString("  Password : ");

        try {
            loggedInUser = authService.login(username, password);
            System.out.println("\n  [✔] Login successful. Welcome, " + loggedInUser.getUsername() + "!");

        } catch (UserNotFoundException e) {
            System.out.println("  [!] " + e.getMessage());
        } catch (SecurityException e) {
            System.out.println("  [!] " + e.getMessage());
        }
    }

    private void handleDeposit() {
        double amount = readDouble("  Enter deposit amount (Rs.): ");
        try {
            bankService.deposit(loggedInUser, amount);
            FileHandler.saveData(dataStore);
        } catch (InvalidAmountException e) {
            System.out.println("  [!] " + e.getMessage());
        }
    }

    private void handleWithdraw() {
        double amount = readDouble("  Enter withdrawal amount (Rs.): ");
        try {
            bankService.withdraw(loggedInUser, amount);
            FileHandler.saveData(dataStore);
        } catch (InvalidAmountException | InsufficientFundsException e) {
            System.out.println("  [!] " + e.getMessage());
        }
    }

    private void handleTransfer() {
        System.out.println("\n  ── Transfer Money ──");
        String recipient = readString("  Recipient username  : ");
        double amount    = readDouble("  Amount to transfer  : ");
        try {
            bankService.transfer(loggedInUser, recipient, amount);
            FileHandler.saveData(dataStore);
        } catch (InvalidAmountException | InsufficientFundsException | UserNotFoundException e) {
            System.out.println("  [!] " + e.getMessage());
        }
    }

    private void handleLogout() {
        System.out.println("\n  [✔] Logged out. See you next time, " + loggedInUser.getUsername() + "!");
        FileHandler.saveData(dataStore);
        loggedInUser = null;
    }

    // ── Input helpers 

    
    private String readString(String prompt) {
        String input;
        do {
            System.out.print(prompt);
            input = scanner.nextLine().trim();
            if (input.isEmpty()) System.out.println("  [!] Input cannot be empty.");
        } while (input.isEmpty());
        return input;
    }

    
    private int readInt(String prompt) {
        System.out.print(prompt);
        try {
            int value = Integer.parseInt(scanner.nextLine().trim());
            return value;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("  [!] Please enter a valid number (e.g. 500 or 1500.50).");
            }
        }
    }

    // ── Display helpers 

    private void printBanner() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════╗");
        System.out.println("  ║         BANK APPLICATION             ║");
        System.out.println("  ╚══════════════════════════════════════╝");
    }

    private void printMenuHeader(String title) {
        System.out.println("\n  ── " + title + " ──");
    }

    private void printSeparator() {
        System.out.println("  ─────────────────────────────────");
    }
}