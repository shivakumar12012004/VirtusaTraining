package com.bank.storage;

import com.bank.models.Account;
import com.bank.models.Transaction;
import com.bank.models.User;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;

public class FileHandler {

    private static final String DATA_DIR   = "data/";
    private static final String USERS_FILE = DATA_DIR + "users.dat";

    // ── Save 
    public static void saveData(DataStore store) {
        ensureDataDirectoryExists();
        // try-with-resources closes the stream automatically, even if an exception fires
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(USERS_FILE)))) {
            oos.writeObject(store);
            System.out.println("  [✔] Data saved successfully.");
        } catch (IOException e) {
            System.err.println("  [!] Could not save data: " + e.getMessage());
        }
    }

    // ── Load 
    public static DataStore loadData() {
        ensureDataDirectoryExists();

        if (!Files.exists(Paths.get(USERS_FILE))) {
            System.out.println("  [i] No saved data found. Starting fresh.");
            return new DataStore();
        }

        try (ObjectInputStream ois = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(USERS_FILE)))) {

            DataStore store = (DataStore) ois.readObject();
            restoreTransactionCounter(store);
            System.out.println("  [✔] Previous data loaded. Welcome back!");
            return store;

        } catch (IOException | ClassNotFoundException e) {
            System.err.println("  [!] Failed to load saved data: " + e.getMessage());
            System.err.println("      Starting with a fresh DataStore.");
            return new DataStore();
        }
    }

    // ── Helpers 
    private static void restoreTransactionCounter(DataStore store) {
        int maxId = 0;
        for (User user : store.getAllUsers()) {
            Account account = user.getAccount();
            int highest = account.getHighestTransactionCounterValue();
            if (highest > maxId) maxId = highest;
        }
        if (maxId > 0) {
            Transaction.setCounter(maxId + 1);
        }
    }

    private static void ensureDataDirectoryExists() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }
}