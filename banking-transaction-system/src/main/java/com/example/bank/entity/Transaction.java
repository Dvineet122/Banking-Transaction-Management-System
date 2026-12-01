package com.example.bank.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions", indexes = {
        @Index(name = "idx_tx_account_created", columnList = "account_id, created_at"),
        @Index(name = "idx_tx_reference", columnList = "reference_id")
})
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Shared by the TRANSFER_OUT / TRANSFER_IN pair of one transfer. */
    @Column(name = "reference_id", nullable = false, length = 36, updatable = false)
    private String referenceId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false, updatable = false)
    private Account account;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15, updatable = false)
    private TransactionType type;

    @Column(nullable = false, precision = 15, scale = 2, updatable = false)
    private BigDecimal amount;

    @Column(name = "balance_after", nullable = false, precision = 15, scale = 2, updatable = false)
    private BigDecimal balanceAfter;

    @Column(name = "counterparty_account", length = 12, updatable = false)
    private String counterpartyAccount;

    @Column(length = 255, updatable = false)
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Transaction() {
    }

    public Transaction(String referenceId, Account account, TransactionType type, BigDecimal amount,
                       BigDecimal balanceAfter, String counterpartyAccount, String description) {
        this.referenceId = referenceId;
        this.account = account;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.counterpartyAccount = counterpartyAccount;
        this.description = description;
    }

    public Long getId() { return id; }
    public String getReferenceId() { return referenceId; }
    public Account getAccount() { return account; }
    public TransactionType getType() { return type; }
    public BigDecimal getAmount() { return amount; }
    public BigDecimal getBalanceAfter() { return balanceAfter; }
    public String getCounterpartyAccount() { return counterpartyAccount; }
    public String getDescription() { return description; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
