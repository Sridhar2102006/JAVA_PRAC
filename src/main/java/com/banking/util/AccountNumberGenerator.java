package com.banking.util;

import java.util.UUID;
import java.util.Locale;

public class AccountNumberGenerator {
    public String generate() {
        return "AC" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase(Locale.ROOT);
    }
}

