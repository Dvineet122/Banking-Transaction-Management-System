package com.example.bank.dto;

import com.example.bank.entity.Transaction;
import com.example.bank.entity.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(
        Long id,
        String referenceId,
        String accountNumber,
        TransactionType type,
        BigDecimal amount,
        BigDecimal balanceAfter,
        String counterpartyAccount,
        String description,
        LocalDateTime createdAt
) {
    public static TransactionResponse from(Transaction t) {
        return new TransactionResponse(t.getId(), t.getReferenceId(), t.getAccount().getAccountNumber(),
                t.getType(), t.getAmount(), t.getBalanceAfter(), t.getCounterpartyAccount(),
                t.getDescription(), t.getCreatedAt());
    }
}
