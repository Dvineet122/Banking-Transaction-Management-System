package com.example.bank.service;

import com.example.bank.dto.*;
import com.example.bank.entity.Account;
import com.example.bank.entity.Transaction;
import com.example.bank.entity.TransactionType;
import com.example.bank.exception.AccountInactiveException;
import com.example.bank.exception.AccountNotFoundException;
import com.example.bank.exception.InsufficientFundsException;
import com.example.bank.exception.InvalidRequestException;
import com.example.bank.repository.AccountRepository;
import com.example.bank.repository.TransactionRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * All money movement happens here.
 *
 * Integrity: every public write method is one database transaction. If anything fails
 * (insufficient funds, exception, crash), the balance changes and ledger rows roll back together.
 *
 * Concurrency: accounts are read with SELECT ... FOR UPDATE (PESSIMISTIC_WRITE), so two requests
 * touching the same account are serialized and can never overwrite each other's balance
 * (no lost updates, no overdraft by racing withdrawals). Transfers lock both accounts in a
 * fixed order (ascending account number) so two opposite transfers cannot deadlock.
 */
@Service
@Transactional
public class TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public TransactionService(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    public TransactionResponse deposit(String accountNumber, AmountRequest request) {
        BigDecimal amount = request.amount().setScale(2);
        Account account = lockActive(accountNumber);

        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);

        Transaction tx = transactionRepository.save(new Transaction(UUID.randomUUID().toString(), account,
                TransactionType.DEPOSIT, amount, account.getBalance(), null, request.description()));
        return TransactionResponse.from(tx);
    }

    public TransactionResponse withdraw(String accountNumber, AmountRequest request) {
        BigDecimal amount = request.amount().setScale(2);
        Account account = lockActive(accountNumber);

        ensureSufficientFunds(account, amount);
        account.setBalance(account.getBalance().subtract(amount));
        accountRepository.save(account);

        Transaction tx = transactionRepository.save(new Transaction(UUID.randomUUID().toString(), account,
                TransactionType.WITHDRAWAL, amount, account.getBalance(), null, request.description()));
        return TransactionResponse.from(tx);
    }

    public TransferResponse transfer(TransferRequest request) {
        String fromNumber = request.fromAccount();
        String toNumber = request.toAccount();
        if (fromNumber.equals(toNumber)) {
            throw new InvalidRequestException("Source and destination accounts must be different");
        }
        BigDecimal amount = request.amount().setScale(2);

        // Always lock in the same global order to avoid deadlocks.
        boolean fromFirst = fromNumber.compareTo(toNumber) < 0;
        Account first = lock(fromFirst ? fromNumber : toNumber);
        Account second = lock(fromFirst ? toNumber : fromNumber);
        Account from = fromFirst ? first : second;
        Account to = fromFirst ? second : first;

        ensureActive(from);
        ensureActive(to);
        ensureSufficientFunds(from, amount);

        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));
        accountRepository.save(from);
        accountRepository.save(to);

        String reference = UUID.randomUUID().toString();
        Transaction out = transactionRepository.save(new Transaction(reference, from,
                TransactionType.TRANSFER_OUT, amount, from.getBalance(), to.getAccountNumber(),
                request.description()));
        transactionRepository.save(new Transaction(reference, to,
                TransactionType.TRANSFER_IN, amount, to.getBalance(), from.getAccountNumber(),
                request.description()));

        return new TransferResponse(reference, from.getAccountNumber(), to.getAccountNumber(), amount,
                from.getBalance(), request.description(), out.getCreatedAt());
    }

    @Transactional(readOnly = true)
    public PageResponse<TransactionResponse> history(String accountNumber, TransactionType type,
                                                     LocalDate from, LocalDate to, int page, int size) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new InvalidRequestException("'from' date must not be after 'to' date");
        }
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));

        PageRequest pageable = PageRequest.of(page, size,
                Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "id")));

        return PageResponse.from(transactionRepository
                .findAll(TransactionSpecification.filter(account.getId(), type, from, to), pageable)
                .map(TransactionResponse::from));
    }

    // ---------- helpers ----------

    private Account lock(String accountNumber) {
        return accountRepository.findByAccountNumberForUpdate(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
    }

    private Account lockActive(String accountNumber) {
        Account account = lock(accountNumber);
        ensureActive(account);
        return account;
    }

    private void ensureActive(Account account) {
        if (!account.isActive()) {
            throw new AccountInactiveException(account.getAccountNumber());
        }
    }

    private void ensureSufficientFunds(Account account, BigDecimal amount) {
        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException(account.getAccountNumber(), account.getBalance(), amount);
        }
    }
}
