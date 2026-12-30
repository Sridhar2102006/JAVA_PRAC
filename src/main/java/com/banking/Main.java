package com.banking;

import com.banking.controller.BankingController;
import com.banking.repository.JdbcAccountRepository;
import com.banking.service.BankingService;

import java.util.Scanner;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        BankingService service = new BankingService(new JdbcAccountRepository(
                System.getenv("DB_URL"),
                System.getenv("DB_USER"),
                System.getenv("DB_PASSWORD")
        ));
        try (Scanner scanner = new Scanner(System.in)) {
            new BankingController(service, scanner).run();
        }
    }
}

