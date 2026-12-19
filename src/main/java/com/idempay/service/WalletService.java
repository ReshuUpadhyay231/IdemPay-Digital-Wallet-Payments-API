package com.idempay.service;

import com.idempay.dto.response.WalletResponse;
import com.idempay.entity.Transaction;
import com.idempay.entity.TransactionStatus;
import com.idempay.entity.TransactionType;
import com.idempay.entity.Wallet;
import com.idempay.exception.ResourceNotFoundException;
import com.idempay.repository.TransactionRepository;
import com.idempay.repository.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class WalletService {

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;

    public WalletService(WalletRepository walletRepository, TransactionRepository transactionRepository) {
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
    }

    public WalletResponse getWalletByUserId(Long userId) {
        Wallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found for user"));
        return new WalletResponse(wallet.getUserId(), wallet.getBalance());
    }

    @Transactional
    public WalletResponse topUp(Long userId, BigDecimal amount) {
        Wallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found for user"));

        wallet.setBalance(wallet.getBalance().add(amount));
        wallet.setVersion(wallet.getVersion() + 1);
        wallet = walletRepository.save(wallet);

        Transaction transaction = new Transaction(
                UUID.randomUUID(),
                wallet.getId(),
                null,
                TransactionType.TOP_UP,
                amount,
                wallet.getBalance(),
                "SUCCESS"
        );
        transactionRepository.save(transaction);

        return new WalletResponse(wallet.getUserId(), wallet.getBalance());
    }
}
