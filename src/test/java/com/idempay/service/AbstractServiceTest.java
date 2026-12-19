package com.idempay.service;

import com.idempay.entity.Transaction;
import com.idempay.entity.Wallet;
import com.idempay.repository.TransactionRepository;
import com.idempay.entity.User;
import com.idempay.repository.WalletRepository;
import com.idempay.entity.IdempotencyKey;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.UUID;

@SpringBootTest
public abstract class AbstractServiceTest {

    @Autowired
    protected TransactionRepository transactionRepository;
    @Autowired
    protected WalletRepository walletRepository;
    @Autowired
    protected IdempotencyKeyRepository idempotencyKeyRepository;

    @BeforeEach
    public void setUp() {
        transactionRepository.deleteAll();
        walletRepository.deleteAll();
        idempotencyKeyRepository.deleteAll();
    }

    protected Wallet createWallet(Long userId) {
        Wallet wallet = new Wallet();
        wallet.setUserId(userId);
        wallet.setBalance(BigDecimal.ZERO);
        wallet.setVersion(0L);
        return walletRepository.save(wallet);
    }
}