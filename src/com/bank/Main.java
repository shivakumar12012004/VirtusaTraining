package com.bank;

import com.bank.logger.TransactionLogger;
import com.bank.services.AuthService;
import com.bank.services.BankService;
import com.bank.storage.DataStore;
import com.bank.storage.FileHandler;
import com.bank.ui.ConsoleUI;


public class Main {

    public static void main(String[] args) {

        System.out.println("\n  Starting Java Command Line Bank...");

        // ── Step 1: Load saved user data 
        DataStore dataStore = FileHandler.loadData();

        // ── Step 2: Start the transaction logger 
        TransactionLogger logger = TransactionLogger.getInstance();
        logger.start();

        // ── Step 3: Create services 
        AuthService authService = new AuthService(dataStore, logger);
        BankService bankService = new BankService(dataStore, logger);

        // ── Step 4: Shutdown hook 
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\n  [i] Shutdown detected. Saving data...");
            FileHandler.saveData(dataStore);
            System.out.println("  [✔] Data saved. Goodbye!");
        }, "ShutdownSaverThread"));

        // ── Step 5: Start the UI 
        ConsoleUI ui = new ConsoleUI(dataStore, authService, bankService);
        ui.start();
    }
}