package com.banking.controller;

import com.banking.model.Account;
import com.banking.service.BankingService;

import java.math.BigDecimal;
import java.util.Scanner;

public class BankingController {
    private final BankingService service;
    private final Scanner scanner;

    public BankingController(BankingService service, Scanner scanner) {
        this.service = service;
        this.scanner = scanner;
    }

    public void run() {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> createAccount();
                    case "2" -> deposit();
                    case "3" -> withdraw();
                    case "4" -> transfer();
                    case "5" -> showAccount();
                    case "6" -> running = false;
                    default -> System.out.println("Invalid option.");
                }
            } catch (IllegalArgumentException exception) {
                System.out.println("Error: " + exception.getMessage());
            }
        }
        System.out.println("Thank you for using Banking System.");
    }

    private void printMenu() {
        System.out.println("\n=== Banking System ===");
        System.out.println("1. Create account");
        System.out.println("2. Deposit");
        System.out.println("3. Withdraw");
        System.out.println("4. Transfer");
        System.out.println("5. Check balance");
        System.out.println("6. Exit");
        System.out.print("Choose an option: ");
    }

    private void createAccount() {
        System.out.print("Holder name: ");
        String name = scanner.nextLine();
        System.out.print("Opening balance: ");
        BigDecimal balance = new BigDecimal(scanner.nextLine().trim());
        Account account = service.createAccount(name, balance);
        System.out.println("Account created: " + account);
    }

    private void deposit() {
        Account account = serviceForMutation("Account number", "Deposit amount");
        if (account != null) {
            System.out.println("Updated account: " + account);
        }
    }

    private void withdraw() {
        Account account = serviceForMutation("Account number", "Withdrawal amount");
        if (account != null) {
            System.out.println("Updated account: " + account);
        }
    }

    private Account serviceForMutation(String accountPrompt, String amountPrompt) {
        System.out.print(accountPrompt + ": ");
        String accountNumber = scanner.nextLine();
        System.out.print(amountPrompt + ": ");
        BigDecimal amount = new BigDecimal(scanner.nextLine().trim());
        if (amountPrompt.startsWith("Deposit")) {
            service.deposit(accountNumber, amount);
        } else {
            service.withdraw(accountNumber, amount);
        }
        return service.findAccount(accountNumber).orElse(null);
    }

    private void transfer() {
        System.out.print("Source account number: ");
        String source = scanner.nextLine();
        System.out.print("Destination account number: ");
        String destination = scanner.nextLine();
        System.out.print("Transfer amount: ");
        BigDecimal amount = new BigDecimal(scanner.nextLine().trim());
        service.transfer(source, destination, amount);
        System.out.println("Transfer completed.");
    }

    private void showAccount() {
        System.out.print("Account number: ");
        String accountNumber = scanner.nextLine();
        Account account = service.findAccount(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        System.out.println(account);
    }
}

