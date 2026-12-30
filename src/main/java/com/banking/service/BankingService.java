package com.banking.service;

import com.banking.model.Account;
import com.banking.repository.AccountRepository;
import com.banking.util.AccountNumberGenerator;

import java.math.BigDecimal;
import java.util.Optional;

public class BankingService {
    private final AccountRepository repository;
    private final AccountNumberGenerator accountNumberGenerator;

    public BankingService(AccountRepository repository) {
        this(repository, new AccountNumberGenerator());
    }

    public BankingService(AccountRepository repository, AccountNumberGenerator accountNumberGenerator) {
        this.repository = repository;
        this.accountNumberGenerator = accountNumberGenerator;
    }

    public Account createAccount(String holderName, BigDecimal openingBalance) {
        if (holderName == null || holderName.isBlank()) {
            throw new IllegalArgumentException("Holder name is required");
        }
        validateAmount(openingBalance, "Opening balance");

        Account account = new Account(
                accountNumberGenerator.generate(),
                holderName.trim(),
                openingBalance
        );
        repository.save(account);
        return account;
    }

    public Optional<Account> findAccount(String accountNumber) {
        return repository.findByAccountNumber(requireAccountNumber(accountNumber));
    }

    public void deposit(String accountNumber, BigDecimal amount) {
        validateAmount(amount, "Deposit amount");
        Account account = getRequiredAccount(accountNumber);
        account.setBalance(account.getBalance().add(amount));
        repository.save(account);
    }

    public void withdraw(String accountNumber, BigDecimal amount) {
        validateAmount(amount, "Withdrawal amount");
        Account account = getRequiredAccount(accountNumber);
        if (account.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }
        account.setBalance(account.getBalance().subtract(amount));
        repository.save(account);
    }

    public void transfer(String fromAccountNumber, String toAccountNumber, BigDecimal amount) {
        validateAmount(amount, "Transfer amount");
        Account source = getRequiredAccount(fromAccountNumber);
        Account destination = getRequiredAccount(toAccountNumber);
        if (source.getAccountNumber().equals(destination.getAccountNumber())) {
            throw new IllegalArgumentException("Source and destination accounts must be different");
        }
        if (source.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }
        repository.transfer(source.getAccountNumber(), destination.getAccountNumber(), amount);
    }

    private Account getRequiredAccount(String accountNumber) {
        return repository.findByAccountNumber(requireAccountNumber(accountNumber))
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
    }

    private String requireAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new IllegalArgumentException("Account number is required");
        }
        return accountNumber.trim();
    }

    private void validateAmount(BigDecimal amount, String label) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(label + " must be zero or greater");
        }
    }
}

