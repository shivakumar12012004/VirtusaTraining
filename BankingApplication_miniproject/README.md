# Java Command Line Banking App

## Project Structure

```
BankingApp_miniproject/
├── src/com/bank/
│   ├── Main.java
│   ├── models/         Transaction.java  Account.java  User.java
│   ├── exceptions/     InsufficientFundsException.java  UserNotFoundException.java
│   │                   InvalidAmountException.java  DuplicateUserException.java
│   ├── services/       AuthService.java  BankService.java
│   ├── storage/        DataStore.java  FileHandler.java
│   ├── logger/         TransactionLogger.java
│   └── ui/             ConsoleUI.java
└── data/               (auto-created at runtime)
    ├── users.dat           ← serialized user data
    └── transactions.log    ← plain text audit log
```

## Compile

```bash
# From the BankingApp/ folder
mkdir -p out
find src -name "*.java" > sources.txt
javac -d out @sources.txt
```

## Run

```bash
# From the BankingApp/ folder
java -cp out com.bank.Main
```

## Features

- Register accounts with opening balance
- Login with SHA-256 hashed passwords
- Deposit / Withdraw / Transfer
- Mini statement (last 5) and full statement
- All data persists across restarts (users.dat)
- All transactions logged to transactions.log asynchronously
- Thread-safe transfers with deadlock prevention
- Auto-save on logout, exit, and Ctrl+C (shutdown hook)
