package com.example.bank.exception;

import java.math.BigDecimal;

public class InsufficientFundsException extends RuntimeException {

    public InsufficientFundsException(String accountNumber, BigDecimal available, BigDecimal requested) {
        super("Insufficient funds in account " + accountNumber
                + ". Available: " + available + ", requested: " + requested);
    }
}
