package com.idempay.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "transactions",
       indexes = {
               @Index(name = "idx_transactions_wallet_created", columnList = "wallet_id, created_at DESC"),
               @Index(name = "idx_transactions_reference", columnList = "reference_id")
       })
@Getter
@Setter
public class Transaction extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reference_id")
    private java.util.UUID referenceId;

    @Column(name = "wallet_id", nullable = false)
    private Long walletId;

    @Column(name = "counterparty_wallet_id")
    private Long counterpartyWalletId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TransactionType type;

    @Column(nullable = false, precision = 19, scale = 2)
    private java.math.BigDecimal amount;

    @Column(name = "balance_after", precision = 19, scale = 2)
    private java.math.BigDecimal balanceAfter;

    @Column(nullable = false, length = 20)
    private String status;

    public Transaction() {
    }

    public Transaction(java.util.UUID referenceId, Long walletId, Long counterpartyWalletId,
                       TransactionType type, java.math.BigDecimal amount,
                       java.math.BigDecimal balanceAfter, String status) {
        this.referenceId = referenceId;
        this.walletId = walletId;
        this.counterpartyWalletId = counterpartyWalletId;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.status = status;
    }
}
