# JAVA_PRAC
# BankingSystem

A simple Java console banking application built with Maven and TiDB.

## Features

- Create accounts
- Deposit and withdraw funds
- Transfer funds between accounts
- Check account balances
- TiDB persistence via JDBC

## TiDB connection

Set these environment variables using the connection details from TiDB Cloud's
Connect dialog. Use a JDBC URL beginning with `jdbc:mysql://`, and keep the
password out of source control:

```bash
export DB_URL='jdbc:mysql://<host>:4000/<database>?sslMode=VERIFY_IDENTITY'
export DB_USER='<username>'
export DB_PASSWORD='<password>'
```

Create the `accounts` table in that database using
`src/main/resources/sql/schema.sql`, then run the application as described
below.

## Run

```bash
mvn clean package
java -jar target/BankingSystem.jar
```

## Test

```bash
mvn test
```