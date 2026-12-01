package com.example.bank.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateAccountRequest(
        @NotBlank(message = "Holder name is required")
        @Size(max = 100, message = "Holder name must not exceed 100 characters")
        String holderName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be a valid email address")
        @Size(max = 120, message = "Email must not exceed 120 characters")
        String email,

        @DecimalMin(value = "0.00", message = "Initial deposit cannot be negative")
        @Digits(integer = 13, fraction = 2, message = "Initial deposit must have at most 2 decimal places")
        BigDecimal initialDeposit
) {
}
