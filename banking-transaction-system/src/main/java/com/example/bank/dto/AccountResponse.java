package com.example.bank.dto;

import com.example.bank.entity.Account;
import com.example.bank.entity.AccountStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AccountResponse(
        Long id,
        String accountNumber,
        String holderName,
        String email,
        BigDecimal balance,
        AccountStatus status,
        LocalDateTime createdAt
) {
    public static AccountResponse from(Account a) {
        return new AccountResponse(a.getId(), a.getAccountNumber(), a.getHolderName(), a.getEmail(),
                a.getBalance(), a.getStatus(), a.getCreatedAt());
    }
}
