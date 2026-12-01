package com.example.bank.controller;

import com.example.bank.dto.*;
import com.example.bank.entity.TransactionType;
import com.example.bank.service.TransactionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api")
public class TransactionController {

    private static final String ACCOUNT_REGEX = "^\\d{12}$";
    private static final String ACCOUNT_MSG = "Account number must be 12 digits";

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/accounts/{accountNumber}/deposit")
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse deposit(
            @PathVariable @Pattern(regexp = ACCOUNT_REGEX, message = ACCOUNT_MSG) String accountNumber,
            @Valid @RequestBody AmountRequest request) {
        return transactionService.deposit(accountNumber, request);
    }

    @PostMapping("/accounts/{accountNumber}/withdraw")
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse withdraw(
            @PathVariable @Pattern(regexp = ACCOUNT_REGEX, message = ACCOUNT_MSG) String accountNumber,
            @Valid @RequestBody AmountRequest request) {
        return transactionService.withdraw(accountNumber, request);
    }

    @PostMapping("/transfers")
    @ResponseStatus(HttpStatus.CREATED)
    public TransferResponse transfer(@Valid @RequestBody TransferRequest request) {
        return transactionService.transfer(request);
    }

    /**
     * Example: GET /api/accounts/123456789012/transactions?type=DEPOSIT&from=2026-01-01&to=2026-12-31&page=0&size=20
     */
    @GetMapping("/accounts/{accountNumber}/transactions")
    public PageResponse<TransactionResponse> history(
            @PathVariable @Pattern(regexp = ACCOUNT_REGEX, message = ACCOUNT_MSG) String accountNumber,
            @RequestParam(required = false) TransactionType type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "page must be >= 0") int page,
            @RequestParam(defaultValue = "10")
            @Min(value = 1, message = "size must be >= 1")
            @Max(value = 100, message = "size must be <= 100") int size) {
        return transactionService.history(accountNumber, type, from, to, page, size);
    }
}
