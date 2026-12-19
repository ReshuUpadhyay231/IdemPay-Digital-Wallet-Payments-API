package com.idempay.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "wallets")
@Getter
@Setter
public class Wallet extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    @Column(nullable = false, precision = 19, scale = 2)
    private java.math.BigDecimal balance;

    @Column(nullable = false)
    private Long version;

    @Column(name = "updated_at")
    private java.time.Instant updatedAt;

    public Wallet() {
    }

    public Wallet(Long userId, java.math.BigDecimal balance) {
        this.userId = userId;
        this.balance = balance;
    }
}
