package com.example.bank.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BalanceResponse(String accountNumber, BigDecimal balance, LocalDateTime asOf) {
}
