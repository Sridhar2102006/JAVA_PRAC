package com.banking.repository;

import com.banking.model.Account;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class JdbcAccountRepository implements AccountRepository {
    private final String url;
    private final String username;
    private final String password;

    public JdbcAccountRepository(String url, String username, String password) {
        if (url == null || url.isBlank() || username == null || username.isBlank() || password == null) {
            throw new IllegalArgumentException("DB_URL, DB_USER, and DB_PASSWORD must be configured");
        }
        this.url = url;
        this.username = username;
        this.password = password;
    }

    @Override
    public void save(Account account) {
        String sql = """
                INSERT INTO accounts (account_number, holder_name, balance)
                VALUES (?, ?, ?)
                ON DUPLICATE KEY UPDATE holder_name = VALUES(holder_name), balance = VALUES(balance)
                """;
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, account.getAccountNumber());
            statement.setString(2, account.getHolderName());
            statement.setBigDecimal(3, account.getBalance());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw databaseError("Could not save account", exception);
        }
    }

    @Override
    public Optional<Account> findByAccountNumber(String accountNumber) {
        String sql = "SELECT account_number, holder_name, balance FROM accounts WHERE account_number = ?";
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, accountNumber);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return Optional.empty();
                }
                return Optional.of(new Account(
                        result.getString("account_number"),
                        result.getString("holder_name"),
                        result.getBigDecimal("balance")
                ));
            }
        } catch (SQLException exception) {
            throw databaseError("Could not find account", exception);
        }
    }

    @Override
    public void transfer(String fromAccountNumber, String toAccountNumber, BigDecimal amount) {
        String debitSql = """
                UPDATE accounts SET balance = balance - ?
                WHERE account_number = ? AND balance >= ?
                """;
        String creditSql = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";
        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement debit = connection.prepareStatement(debitSql);
                 PreparedStatement credit = connection.prepareStatement(creditSql)) {
                debit.setBigDecimal(1, amount);
                debit.setString(2, fromAccountNumber);
                debit.setBigDecimal(3, amount);
                if (debit.executeUpdate() != 1) {
                    throw new IllegalArgumentException("Insufficient balance or source account not found");
                }

                credit.setBigDecimal(1, amount);
                credit.setString(2, toAccountNumber);
                if (credit.executeUpdate() != 1) {
                    throw new IllegalArgumentException("Destination account not found");
                }
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            }
        } catch (SQLException exception) {
            throw databaseError("Could not complete transfer", exception);
        }
    }

    private Connection openConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    private IllegalStateException databaseError(String message, SQLException cause) {
        return new IllegalStateException(message + ": " + cause.getMessage(), cause);
    }
}
