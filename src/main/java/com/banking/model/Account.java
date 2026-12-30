package com.banking.model;

import java.math.BigDecimal;
import java.util.Objects;

public class Account {
    private final String accountNumber;
    private final String holderName;
    private BigDecimal balance;

    public Account(String accountNumber, String holderName, BigDecimal balance) {
        this.accountNumber = Objects.requireNonNull(accountNumber);
        this.holderName = Objects.requireNonNull(holderName);
        this.balance = Objects.requireNonNull(balance);
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getHolderName() {
        return holderName;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = Objects.requireNonNull(balance);
    }

    @Override
    public String toString() {
        return "Account[" + accountNumber + ", " + holderName + ", $" + balance + "]";
    }
}

