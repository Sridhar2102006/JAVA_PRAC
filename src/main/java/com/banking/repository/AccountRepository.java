package com.banking.repository;

import com.banking.model.Account;

import java.math.BigDecimal;
import java.util.Optional;

public interface AccountRepository {
    void save(Account account);

    Optional<Account> findByAccountNumber(String accountNumber);

    void transfer(String fromAccountNumber, String toAccountNumber, BigDecimal amount);
}

