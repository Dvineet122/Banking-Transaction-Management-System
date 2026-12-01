package com.example.bank.exception;

public class AccountInactiveException extends RuntimeException {

    public AccountInactiveException(String accountNumber) {
        super("Account is not active: " + accountNumber);
    }
}
