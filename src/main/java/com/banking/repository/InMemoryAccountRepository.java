package com.banking.repository;

import com.banking.model.Account;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryAccountRepository implements AccountRepository {
    private final Map<String, Account> accounts = new ConcurrentHashMap<>();

    @Override
    public void save(Account account) {
        accounts.put(account.getAccountNumber(), account);
    }

    @Override
    public Optional<Account> findByAccountNumber(String accountNumber) {
        return Optional.ofNullable(accounts.get(accountNumber));
    }

    @Override
    public synchronized void transfer(String fromAccountNumber, String toAccountNumber, BigDecimal amount) {
        Account source = findByAccountNumber(fromAccountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        Account destination = findByAccountNumber(toAccountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        if (source.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }
        source.setBalance(source.getBalance().subtract(amount));
        destination.setBalance(destination.getBalance().add(amount));
    }
}

