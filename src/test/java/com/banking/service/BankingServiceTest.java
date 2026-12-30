package com.banking.service;

import com.banking.model.Account;
import com.banking.repository.InMemoryAccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BankingServiceTest {
    private BankingService service;

    @BeforeEach
    void setUp() {
        service = new BankingService(new InMemoryAccountRepository());
    }

    @Test
    void createsAccountAndDepositsMoney() {
        Account account = service.createAccount("Alice", new BigDecimal("100"));

        service.deposit(account.getAccountNumber(), new BigDecimal("25"));

        assertEquals(new BigDecimal("125"), account.getBalance());
    }

    @Test
    void rejectsWithdrawalAboveBalance() {
        Account account = service.createAccount("Bob", new BigDecimal("50"));

        assertThrows(IllegalArgumentException.class,
                () -> service.withdraw(account.getAccountNumber(), new BigDecimal("51")));
    }

    @Test
    void transfersBetweenAccounts() {
        Account source = service.createAccount("Source", new BigDecimal("200"));
        Account destination = service.createAccount("Destination", BigDecimal.ZERO);

        service.transfer(source.getAccountNumber(), destination.getAccountNumber(), new BigDecimal("75"));

        assertEquals(new BigDecimal("125"), source.getBalance());
        assertEquals(new BigDecimal("75"), destination.getBalance());
    }

    @Test
    void rejectsTransferToSameAccount() {
        Account account = service.createAccount("Same account", new BigDecimal("200"));

        assertThrows(IllegalArgumentException.class,
                () -> service.transfer(account.getAccountNumber(), account.getAccountNumber(),
                        new BigDecimal("50")));
    }
}
