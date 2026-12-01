package com.example.bank.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransferResponse(
        String referenceId,
        String fromAccount,
        String toAccount,
        BigDecimal amount,
        BigDecimal fromAccountBalanceAfter,
        String description,
        LocalDateTime createdAt
) {
}
