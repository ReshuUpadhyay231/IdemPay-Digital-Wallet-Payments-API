package com.idempay.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.idempay.dto.request.TransferRequest;
import com.idempay.dto.response.TransactionResponse;
import com.idempay.entity.*;
import com.idempay.exception.*;
import com.idempay.repository.*;
import com.idempay.util.HashUtil;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Service
public class TransferService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final IdempotencyKeyRepository idempotencyKeyRepository;
    private final ObjectMapper objectMapper;

    public TransferService(UserRepository userRepository, WalletRepository walletRepository,
                           TransactionRepository transactionRepository,
                           IdempotencyKeyRepository idempotencyKeyRepository,
                           ObjectMapper objectMapper) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
        this.idempotencyKeyRepository = idempotencyKeyRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public TransactionResponse transfer(Long senderUserId, String idemKey, TransferRequest request) {
        String requestHash = HashUtil.sha256(request.getReceiverEmail() + "_" + request.getAmount().toPlainString());

        if (idemKey != null && !idemKey.trim().isEmpty()) {
            Optional<IdempotencyKey> existingKeyOpt = idempotencyKeyRepository.findByUserIdAndIdemKey(senderUserId, idemKey);
            if (existingKeyOpt.isPresent()) {
                IdempotencyKey existingKey = existingKeyOpt.get();
                if (!existingKey.getRequestHash().equals(requestHash)) {
                    throw new IdempotencyConflictException("Idempotency key reused with different request payload");
                }
                try {
                    return objectMapper.readValue(existingKey.getResponseBody(), TransactionResponse.class);
                } catch (Exception e) {
                    throw new RuntimeException("Failed to parse stored idempotency response", e);
                }
            }
        }

        User senderUser = userRepository.findById(senderUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Sender not found"));
        User receiverUser = userRepository.findByEmail(request.getReceiverEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Receiver not found"));

        if (senderUser.getId().equals(receiverUser.getId())) {
            throw new InvalidTransferException("Cannot transfer money to yourself");
        }

        Wallet senderWallet = walletRepository.findByUserId(senderUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Sender wallet not found"));
        Wallet receiverWallet = walletRepository.findByUserId(receiverUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Receiver wallet not found"));

        // Lock wallets in ascending order of id to prevent deadlocks
        Wallet firstLock = senderWallet.getId() < receiverWallet.getId() ? senderWallet : receiverWallet;
        Wallet secondLock = senderWallet.getId() < receiverWallet.getId() ? receiverWallet : senderWallet;

        walletRepository.findByIdForUpdate(firstLock.getId());
        walletRepository.findByIdForUpdate(secondLock.getId());

        // Refresh instances after lock
        senderWallet = walletRepository.findByUserId(senderUser.getId()).get();
        receiverWallet = walletRepository.findByUserId(receiverUser.getId()).get();

        if (senderWallet.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientBalanceException("Insufficient balance");
        }

        senderWallet.setBalance(senderWallet.getBalance().subtract(request.getAmount()));
        senderWallet.setVersion(senderWallet.getVersion() + 1);
        walletRepository.save(senderWallet);

        receiverWallet.setBalance(receiverWallet.getBalance().add(request.getAmount()));
        receiverWallet.setVersion(receiverWallet.getVersion() + 1);
        walletRepository.save(receiverWallet);

        UUID referenceId = UUID.randomUUID();

        Transaction debitTx = new Transaction(
                referenceId,
                senderWallet.getId(),
                receiverWallet.getId(),
                TransactionType.TRANSFER_DEBIT,
                request.getAmount(),
                senderWallet.getBalance(),
                "SUCCESS"
        );
        transactionRepository.save(debitTx);

        Transaction creditTx = new Transaction(
                referenceId,
                receiverWallet.getId(),
                senderWallet.getId(),
                TransactionType.TRANSFER_CREDIT,
                request.getAmount(),
                receiverWallet.getBalance(),
                "SUCCESS"
        );
        transactionRepository.save(creditTx);

        TransactionResponse response = new TransactionResponse(
                debitTx.getId(),
                referenceId,
                receiverWallet.getId(),
                debitTx.getType().name(),
                debitTx.getAmount(),
                debitTx.getBalanceAfter(),
                debitTx.getStatus(),
                debitTx.getCreatedAt()
        );

        if (idemKey != null && !idemKey.trim().isEmpty()) {
            try {
                String responseBody = objectMapper.writeValueAsString(response);
                IdempotencyKey idemRecord = new IdempotencyKey(
                        senderUserId,
                        idemKey,
                        requestHash,
                        responseBody,
                        200
                );
                idempotencyKeyRepository.save(idemRecord);
            } catch (DataIntegrityViolationException dive) {
                // Concurrent request with same idempotency key inserted first
                IdempotencyKey existingKey = idempotencyKeyRepository.findByUserIdAndIdemKey(senderUserId, idemKey)
                        .orElseThrow(() -> dive);
                try {
                    return objectMapper.readValue(existingKey.getResponseBody(), TransactionResponse.class);
                } catch (Exception e) {
                    throw new RuntimeException("Failed to parse stored idempotency response", e);
                }
            } catch (Exception e) {
                throw new RuntimeException("Failed to save idempotency record", e);
            }
        }

        return response;
    }
}
