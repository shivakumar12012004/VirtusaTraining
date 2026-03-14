package com.bank.logger;

import com.bank.models.Transaction;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Writes transaction records to data/transactions.log asynchronously.
 *
 * How it works:
 *   1. BankService calls logger.log(...) — this puts a formatted string
 *      into a BlockingQueue and returns immediately (no file I/O on the
 *      calling thread, so the user isn't waiting for disk writes).
 *   2. A background daemon thread sits in an infinite loop, taking entries
 *      from the queue one by one and appending them to the log file.
 *
 * BlockingQueue is thread-safe by design — no manual synchronisation needed
 * between the producer (BankService) and the consumer (the writer thread).
 */
public class TransactionLogger {

    private static final String LOG_FILE = "data/transactions.log";
    private static final DateTimeFormatter fmt =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    // Unbounded queue — entries accumulate here until the writer thread catches up
    private final BlockingQueue<String> logQueue = new LinkedBlockingQueue<>();

    // Single instance — the app creates one logger and shares it everywhere
    private static TransactionLogger instance;

    private TransactionLogger() {}

    public static synchronized TransactionLogger getInstance() {
        if (instance == null) instance = new TransactionLogger();
        return instance;
    }

    // ── Start ──────────────────────────────────────────────────────────────────

    /**
     * Kicks off the background writer thread.
     * setDaemon(true) means the JVM won't wait for this thread to finish
     * when the user exits — it dies automatically with the main thread.
     */
    public void start() {
        Thread writerThread = new Thread(this::writeLoop, "LogWriterThread");
        writerThread.setDaemon(true);
        writerThread.start();
        System.out.println("  [✔] Transaction logger started.");
    }

    // ── Public API ─────────────────────────────────────────────────────────────

    /**
     * Formats a transaction log entry and queues it for writing.
     * Returns immediately — the actual disk write happens on the background thread.
     */
    public void log(String username, String accountNumber, Transaction txn) {
        // StringBuilder builds the log line without creating lots of temp Strings
        StringBuilder sb = new StringBuilder();
        sb.append("[").append(LocalDateTime.now().format(fmt)).append("] ");
        sb.append("USER: ").append(String.format("%-15s", username)).append(" | ");
        sb.append("ACC: ").append(accountNumber).append(" | ");
        sb.append("TXN: ").append(txn.getTransactionId()).append(" | ");
        sb.append(String.format("%-14s", txn.getType())).append(" | ");
        sb.append(String.format("Rs. %10.2f", txn.getAmount())).append(" | ");
        sb.append(String.format("BAL: Rs. %10.2f", txn.getBalanceAfter())).append(" | ");
        sb.append(txn.getDescription());

        // put() blocks if the queue is full, but LinkedBlockingQueue is unbounded so it never blocks here
        try {
            logQueue.put(sb.toString());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Convenience overload — logs a plain message (e.g. login/logout events).
     */
    public void logEvent(String message) {
        String entry = "[" + LocalDateTime.now().format(fmt) + "] EVENT  | " + message;
        try {
            logQueue.put(entry);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // ── Background writer ─────────────────────────────────────────────────────

    /**
     * Runs forever on the daemon thread.
     * take() blocks until there is something in the queue — no busy-waiting,
     * no CPU waste while the app is idle.
     */
    private void writeLoop() {
        // append=true so we add to the file rather than overwriting it each run
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(LOG_FILE, true))) {
            while (true) {
                try {
                    String entry = logQueue.take(); // blocks here when queue is empty
                    writer.write(entry);
                    writer.newLine();
                    writer.flush(); // flush after each entry so the file is always up to date
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (IOException e) {
                    System.err.println("  [!] Logger write error: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("  [!] Logger could not open log file: " + e.getMessage());
        }
    }
}