package com.example.bank.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record TransferRequest(
        @NotBlank(message = "Source account number is required")
        @Pattern(regexp = "^\\d{12}$", message = "Account number must be 12 digits")
        String fromAccount,

        @NotBlank(message = "Destination account number is required")
        @Pattern(regexp = "^\\d{12}$", message = "Account number must be 12 digits")
        String toAccount,

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be at least 0.01")
        @Digits(integer = 13, fraction = 2, message = "Amount must have at most 2 decimal places")
        BigDecimal amount,

        @Size(max = 255, message = "Description must not exceed 255 characters")
        String description
) {
}
