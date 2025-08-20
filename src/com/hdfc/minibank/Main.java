package com.hdfc.minibank;

import com.hdfc.minibank.domain.Customer;
import com.hdfc.minibank.domain.Transaction;
import com.hdfc.minibank.domain.accounts.Account;
import com.hdfc.minibank.domain.accounts.CurrentAccount;
import com.hdfc.minibank.domain.accounts.SavingsAccount;
import com.hdfc.minibank.domain.enums.AccountType;
import com.hdfc.minibank.domain.enums.TransactionType;
import com.hdfc.minibank.exceptions.InsufficientBalanceException;
import com.hdfc.minibank.exceptions.InvalidAccountException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Optional;
import java.util.Scanner;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.*;
/**
 * Main application class (console-based).
 *
 * What you will see here:
 * - Collections: Map for fast lookup; List for transaction log.
 * - Java 8 Streams, Lambdas, Functional interfaces (Predicate).
 * - Regex validation (used inside Customer).
 * - Exception handling and propagation with custom exceptions.
 * - Concurrency: synchronized account methods + ExecutorService for transfers.
 * - Demo mode showing end-to-end flow.
 */
public class Main {

    // === In-memory 'database' (Collections Framework) ===
    private static final Map<String, Customer> CUSTOMERS = new HashMap<>();
    private static final Map<String, Account> ACCOUNTS = new HashMap<>();
    private static final List<Transaction> TRANSACTIONS = Collections.synchronizedList(new ArrayList<>());

    // Id generators (Atomic* are thread-safe)
    private static final AtomicInteger CUSTOMER_SEQ = new AtomicInteger(1);
    private static final AtomicLong ACCOUNT_SEQ = new AtomicLong(1);

    private static final DateTimeFormatter DOB_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static void main(String[] args) {
        System.out.println("=== HDFC Mini Bank - Java Training Project ===");
        System.out.println("Welcome to the Banking Application!\n");

        try (Scanner sc = new Scanner(System.in)) {
            boolean running = true;
            while (running) {
                printMenu();
                String choice = sc.nextLine().trim();
                switch (choice) {
                    case "1": registerCustomer(sc); break;
                    case "2": createAccount(sc); break;
                    case "3": performTransactions(sc); break;
                    case "4": viewAccountDetails(sc); break;
                    case "5": viewTransactionHistory(sc); break;
                    case "6": simulateConcurrentTransfers(); break;
                    case "7": demoMode(); break;
                    case "8": running = false; break;
                    default: System.out.println("Invalid option. Try again.\n");
                }
            }
        } catch (Exception e) {
            // top-level catch to avoid abrupt termination; real apps would log this
            System.err.println("Fatal error: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("Goodbye!");
    }

    private static void printMenu() {
        System.out.println("=== Main Menu ===");
        System.out.println("1. Register New Customer");
        System.out.println("2. Create Account");
        System.out.println("3. Perform Transactions");
        System.out.println("4. View Account Details");
        System.out.println("5. View Transaction History");
        System.out.println("6. Simulate Concurrent Transfers");
        System.out.println("7. Demo Mode (Complete Flow)");
        System.out.println("8. Exit");
        System.out.print("Choose an option: ");
    }

    // ===== Customer Management =====
    private static void registerCustomer(Scanner sc) {
        try {
            System.out.print("Name: ");
            String name = sc.nextLine();
            System.out.print("Email: ");
            String email = sc.nextLine();
            System.out.print("Phone (10 digits starting 6-9): ");
            String phone = sc.nextLine();
            System.out.print("Date of Birth (yyyy-MM-dd): ");
            LocalDate dob = LocalDate.parse(sc.nextLine(), DOB_FMT);

            String id = String.format("C%04d", CUSTOMER_SEQ.getAndIncrement());
            Customer c = new Customer(id, name, email, phone, dob);
            CUSTOMERS.put(c.getId(), c);
            System.out.println("Registered: " + c + "\n");
        } catch (Exception ex) {
            System.out.println("Registration failed: " + ex.getMessage() + "\n");
        }
    }

    // ===== Account Management =====
    private static void createAccount(Scanner sc) {
        try {
            System.out.print("Enter existing Customer ID (e.g., C0001): ");
            String cid = sc.nextLine().trim();
            if (!CUSTOMERS.containsKey(cid)) {
                System.out.println("No such customer.\n");
                return;
            }

            System.out.print("Account Type (1=Savings, 2=Current): ");
            String t = sc.nextLine().trim();
            AccountType type = "1".equals(t) ? AccountType.SAVINGS : AccountType.CURRENT;

            System.out.print("Opening Balance: ");
            BigDecimal opening = new BigDecimal(sc.nextLine().trim()).setScale(2, RoundingMode.HALF_UP);

            String accNo = generateAccountNo();
            Account acc = (type == AccountType.SAVINGS)
                    ? new SavingsAccount(accNo, cid, opening)
                    : new CurrentAccount(accNo, cid, opening);

            ACCOUNTS.put(accNo, acc);
            System.out.println("Created: " + acc + "\n");
        } catch (Exception ex) {
            System.out.println("Account creation failed: " + ex.getMessage() + "\n");
        }
    }

    // ===== Transaction Operations =====
    private static void performTransactions(Scanner sc) {
        System.out.println("1. Deposit  2. Withdraw  3. Transfer");
        String op = sc.nextLine().trim();
        try {
            switch (op) {
                case "1": // Deposit
                    System.out.print("Account No: ");
                    String a1 = sc.nextLine().trim();
                    Account acc1 = getAccountOrThrow(a1);
                    System.out.print("Amount: ");
                    BigDecimal dep = new BigDecimal(sc.nextLine().trim());
                    acc1.deposit(dep);
                    TRANSACTIONS.add(new Transaction(a1, TransactionType.DEPOSIT, dep, null));
                    System.out.println("✓ Deposit successful\n");
                    break;

                case "2": // Withdraw
                    System.out.print("Account No: ");
                    String a2 = sc.nextLine().trim();
                    Account acc2 = getAccountOrThrow(a2);
                    System.out.print("Amount: ");
                    BigDecimal wd = new BigDecimal(sc.nextLine().trim());
                    acc2.withdraw(wd);
                    TRANSACTIONS.add(new Transaction(a2, TransactionType.WITHDRAWAL, wd, null));
                    System.out.println("✓ Withdrawal successful\n");
                    break;

                case "3": // Transfer
                    System.out.print("From Account: ");
                    String from = sc.nextLine().trim();
                    System.out.print("To Account: ");
                    String to = sc.nextLine().trim();
                    System.out.print("Amount: ");
                    BigDecimal amt = new BigDecimal(sc.nextLine().trim());
                    transfer(from, to, amt);
                    System.out.println("✓ Transfer successful\n");
                    break;

                default:
                    System.out.println("Invalid choice\n");
            }
        } catch (InvalidAccountException | InsufficientBalanceException | NumberFormatException ex) {
            System.out.println("Operation failed: " + ex.getMessage() + "\n");
        }
    }

    // ===== Viewers =====
    private static void viewAccountDetails(Scanner sc) {
        try {
            System.out.print("Account No: ");
            String accNo = sc.nextLine().trim();
            Account acc = getAccountOrThrow(accNo);
            System.out.println("Account: " + acc);
            System.out.println("Interest (polymorphic): " + acc.calculateInterest());
            System.out.println("Minimum Balance: " + acc.minBalance() + "\n");
        } catch (Exception ex) {
            System.out.println("Lookup failed: " + ex.getMessage() + "\n");
        }
    }

    private static void viewTransactionHistory(Scanner sc) {
        System.out.print("Account No: ");
        String accNo = sc.nextLine().trim();

        // Java 8 Streams demo: filter, sort, collect
        List<Transaction> list = TRANSACTIONS.stream()
                .filter(t -> t.getAccountNo().equals(accNo))
                .sorted(Comparator.comparing(Transaction::getTimestamp))
                .collect(Collectors.toList());

        if (list.isEmpty()) {
            System.out.println("No transactions found.\n");
            return;
        }

        System.out.println("-- Transaction history --");
        list.forEach(t -> System.out.println("  " + t));
        // Bonus: group by type (Streams + Collectors.groupingBy)
        Map<TransactionType, Long> byType = list.stream()
                .collect(Collectors.groupingBy(Transaction::getType, Collectors.counting()));
        System.out.println("Summary by type: " + byType + "\n");
    }

    // ===== Concurrency demo =====
    private static void simulateConcurrentTransfers() {
        System.out.println("Simulating concurrent transfers...");

        // Ensure we have at least two accounts; else create demo ones
        if (ACCOUNTS.size() < 2) {
            String cid = String.format("C%04d", CUSTOMER_SEQ.getAndIncrement());
            CUSTOMERS.put(cid, new Customer(cid, "Demo User", "demo@bank.com", "9876543210", LocalDate.of(1990,1,1)));
            Account a = new SavingsAccount(generateAccountNo(), cid, new BigDecimal("10000"));
            Account b = new CurrentAccount(generateAccountNo(), cid, new BigDecimal("5000"));
            ACCOUNTS.put(a.getAccountNo(), a);
            ACCOUNTS.put(b.getAccountNo(), b);
        }

        List<Account> list = new ArrayList<>(ACCOUNTS.values());
        if (list.size() < 2) return; // safety

        Account a1 = list.get(0);
        Account a2 = list.get(1);

        ExecutorService pool = Executors.newFixedThreadPool(5);
        List<Callable<Boolean>> tasks = new ArrayList<>();

        // Create 10 small transfers back-and-forth
        for (int i = 0; i < 10; i++) {
            Account from = (i % 2 == 0) ? a1 : a2;
            Account to = (i % 2 == 0) ? a2 : a1;
            BigDecimal amount = new BigDecimal("100.00");
            tasks.add(() -> {
                try {
                    transfer(from.getAccountNo(), to.getAccountNo(), amount);
                    return true;
                } catch (Exception e) {
                    return false;
                }
            });
        }

        try {
            List<Future<Boolean>> results = pool.invokeAll(tasks);
            long success = results.stream().filter(f -> {
                try { return f.get(); } catch (Exception e) { return false; }
            }).count();
            System.out.println("Completed " + success + "/" + tasks.size() + " transfers.");
            System.out.println("Balances => " + a1.getAccountNo() + ": " + a1.getBalance()
                    + ", " + a2.getAccountNo() + ": " + a2.getBalance() + "\n");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            pool.shutdown();
        }
    }

    // ===== Demo Mode =====
    private static void demoMode() {
        System.out.println("\n=== Demo Mode - Complete Banking Flow ===");
        System.out.println("1. Registering customers...");
        String c1 = String.format("C%04d", CUSTOMER_SEQ.getAndIncrement());
        String c2 = String.format("C%04d", CUSTOMER_SEQ.getAndIncrement());
        CUSTOMERS.put(c1, new Customer(c1, "Alice", "alice@example.com", "9876543210", LocalDate.of(1995,5,20)));
        CUSTOMERS.put(c2, new Customer(c2, "Bob", "bob@example.com", "9123456789", LocalDate.of(1992,3,15)));
        System.out.println("✓ Customers registered successfully");

        System.out.println("2. Creating accounts...");
        Account sAcc = new SavingsAccount(generateAccountNo(), c1, new BigDecimal("5000.00"));
        Account cAcc = new CurrentAccount(generateAccountNo(), c2, new BigDecimal("3000.00"));
        ACCOUNTS.put(sAcc.getAccountNo(), sAcc);
        ACCOUNTS.put(cAcc.getAccountNo(), cAcc);
        System.out.println("✓ Accounts created successfully");

        System.out.println("3. Performing transactions...");
        sAcc.deposit(new BigDecimal("1000.00"));
        TRANSACTIONS.add(new Transaction(sAcc.getAccountNo(), TransactionType.DEPOSIT, new BigDecimal("1000.00"), null));
        try {
            sAcc.withdraw(new BigDecimal("800.00"));
            TRANSACTIONS.add(new Transaction(sAcc.getAccountNo(), TransactionType.WITHDRAWAL, new BigDecimal("800.00"), null));

            transfer(sAcc.getAccountNo(), cAcc.getAccountNo(), new BigDecimal("200.00"));
        } catch (InsufficientBalanceException | InvalidAccountException e) {
            System.out.println("Demo transfer failed: " + e.getMessage());
        }
        System.out.println("✓ Deposit successful");
        System.out.println("✓ Withdrawal successful");
        System.out.println("✓ Transfer successful");

        System.out.println("4. Account details:");
        System.out.println("Savings Account: " + sAcc.getBalance() + " (Interest: " + sAcc.calculateInterest() + ")");
        System.out.println("Current Account: " + cAcc.getBalance() + " (Interest: " + cAcc.calculateInterest() + ")");

        System.out.println("5. Transaction history (using Java 8 Streams):");
        List<Transaction> history = TRANSACTIONS.stream()
                .filter(t -> t.getAccountNo().equals(sAcc.getAccountNo()) || t.getAccountNo().equals(cAcc.getAccountNo()))
                .sorted(Comparator.comparing(Transaction::getTimestamp))
                .collect(Collectors.toList());
        history.forEach(t -> System.out.println("  " + t));

        System.out.println("6. Demonstrating polymorphism:");
        System.out.println("  SavingsAccount - Min Balance: " + sAcc.minBalance() + ", Interest Rate: 4.5%");
        System.out.println("  CurrentAccount - Min Balance: " + cAcc.minBalance() + ", Interest Rate: 0.0%");

        System.out.println("\n=== Demo completed successfully! ===\n");
    }

    // ===== Helpers =====
    private static String generateAccountNo() {
        return String.format("A%06d", ACCOUNT_SEQ.getAndIncrement());
    }

    private static Account getAccountOrThrow(String accNo) throws InvalidAccountException {
        Account acc = ACCOUNTS.get(accNo);
        if (acc == null) throw new InvalidAccountException("Account not found: " + accNo);
        return acc;
    }

    /**
     * Thread-safe transfer using a fixed lock ordering to avoid deadlocks.
     * Demonstrates:
     *  - synchronized blocks
     *  - calling synchronized methods (withdraw/deposit)
     *  - custom exceptions propagation
     */
    private static void transfer(String fromAccNo, String toAccNo, BigDecimal amount)
            throws InvalidAccountException, InsufficientBalanceException {

        if (fromAccNo.equals(toAccNo)) throw new IllegalArgumentException("Cannot transfer to same account");
        Account from = getAccountOrThrow(fromAccNo);
        Account to = getAccountOrThrow(toAccNo);

        // Lock ordering by account number to prevent deadlocks when multiple transfers occur concurrently
        Account first = from.getAccountNo().compareTo(to.getAccountNo()) < 0 ? from : to;
        Account second = first == from ? to : from;

        synchronized (first) {
            synchronized (second) {
                from.withdraw(amount);  // may throw InsufficientBalanceException
                to.deposit(amount);

                // Record transactions (two entries for clarity)
                TRANSACTIONS.add(new Transaction(from.getAccountNo(), TransactionType.TRANSFER, amount.negate(), to.getAccountNo()));
                TRANSACTIONS.add(new Transaction(to.getAccountNo(), TransactionType.TRANSFER, amount, from.getAccountNo()));
            }
        }
    }
}
