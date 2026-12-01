package com.example.bank.controller;

import com.example.bank.dto.AccountResponse;
import com.example.bank.dto.BalanceResponse;
import com.example.bank.dto.CreateAccountRequest;
import com.example.bank.dto.PageResponse;
import com.example.bank.service.AccountService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private static final String ACCOUNT_REGEX = "^\\d{12}$";
    private static final String ACCOUNT_MSG = "Account number must be 12 digits";

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<AccountResponse> create(@Valid @RequestBody CreateAccountRequest request) {
        AccountResponse created = accountService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{accountNumber}").buildAndExpand(created.accountNumber()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public PageResponse<AccountResponse> list(
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "page must be >= 0") int page,
            @RequestParam(defaultValue = "10")
            @Min(value = 1, message = "size must be >= 1")
            @Max(value = 100, message = "size must be <= 100") int size) {
        return accountService.list(page, size);
    }

    @GetMapping("/{accountNumber}")
    public AccountResponse get(@PathVariable @Pattern(regexp = ACCOUNT_REGEX, message = ACCOUNT_MSG)
                               String accountNumber) {
        return accountService.getByAccountNumber(accountNumber);
    }

    @GetMapping("/{accountNumber}/balance")
    public BalanceResponse balance(@PathVariable @Pattern(regexp = ACCOUNT_REGEX, message = ACCOUNT_MSG)
                                   String accountNumber) {
        return accountService.getBalance(accountNumber);
    }

    @PostMapping("/{accountNumber}/close")
    public AccountResponse close(@PathVariable @Pattern(regexp = ACCOUNT_REGEX, message = ACCOUNT_MSG)
                                 String accountNumber) {
        return accountService.close(accountNumber);
    }
}
