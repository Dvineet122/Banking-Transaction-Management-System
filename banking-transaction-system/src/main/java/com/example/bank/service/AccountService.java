package com.example.bank.service;

import com.example.bank.dto.AccountResponse;
import com.example.bank.dto.BalanceResponse;
import com.example.bank.dto.CreateAccountRequest;
import com.example.bank.dto.PageResponse;
import com.example.bank.entity.Account;
import com.example.bank.entity.AccountStatus;
import com.example.bank.entity.Transaction;
import com.example.bank.entity.TransactionType;
import com.example.bank.exception.AccountNotFoundException;
import com.example.bank.exception.BusinessRuleException;
import com.example.bank.exception.DuplicateResourceException;
import com.example.bank.repository.AccountRepository;
import com.example.bank.repository.TransactionRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Transactional
public class AccountService {

    private static final int MAX_NUMBER_ATTEMPTS = 10;

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final SecureRandom random = new SecureRandom();

    public AccountService(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    public AccountResponse create(CreateAccountRequest request) {
        String email = request.email().trim();
        if (accountRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("An account already exists for email: " + email);
        }

        BigDecimal initial = request.initialDeposit() == null
                ? BigDecimal.ZERO.setScale(2)
                : request.initialDeposit().setScale(2);

        Account account = new Account();
        account.setAccountNumber(generateAccountNumber());
        account.setHolderName(request.holderName().trim());
        account.setEmail(email);
        account.setBalance(initial);
        Account saved = accountRepository.save(account);

        if (initial.signum() > 0) {
            transactionRepository.save(new Transaction(UUID.randomUUID().toString(), saved,
                    TransactionType.DEPOSIT, initial, initial, null, "Initial deposit"));
        }
        return AccountResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public AccountResponse getByAccountNumber(String accountNumber) {
        return AccountResponse.from(find(accountNumber));
    }

    @Transactional(readOnly = true)
    public PageResponse<AccountResponse> list(int page, int size) {
        return PageResponse.from(accountRepository
                .findAll(PageRequest.of(page, size, Sort.by("id")))
                .map(AccountResponse::from));
    }

    @Transactional(readOnly = true)
    public BalanceResponse getBalance(String accountNumber) {
        Account account = find(accountNumber);
        return new BalanceResponse(account.getAccountNumber(), account.getBalance(), LocalDateTime.now());
    }

    public AccountResponse close(String accountNumber) {
        Account account = accountRepository.findByAccountNumberForUpdate(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
        if (!account.isActive()) {
            throw new BusinessRuleException("Account is already closed: " + accountNumber);
        }
        if (account.getBalance().signum() != 0) {
            throw new BusinessRuleException("Account can only be closed when its balance is zero. Current balance: "
                    + account.getBalance());
        }
        account.setStatus(AccountStatus.CLOSED);
        return AccountResponse.from(accountRepository.save(account));
    }

    private Account find(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
    }

    private String generateAccountNumber() {
        for (int i = 0; i < MAX_NUMBER_ATTEMPTS; i++) {
            String candidate = String.format("%012d", Math.floorMod(random.nextLong(), 1_000_000_000_000L));
            if (!accountRepository.existsByAccountNumber(candidate)) {
                return candidate;
            }
        }
        throw new IllegalStateException("Could not generate a unique account number");
    }
}
