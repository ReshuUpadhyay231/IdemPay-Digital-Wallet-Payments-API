package com.idempay.service;

import com.idempay.dto.response.PageResponse;
import com.idempay.dto.response.TransactionResponse;
import com.idempay.entity.Transaction;
import com.idempay.entity.TransactionType;
import com.idempay.mapper.TransactionMapper;
import com.idempay.repository.TransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public PageResponse<TransactionResponse> getUserTransactions(Long walletId, Pageable pageable,
                                                                 String type, String from, String to) {
        Page<Transaction> page = transactionRepository.findByWalletId(walletId, pageable);

        return new PageResponse<>(
                page.getContent().stream().map(TransactionMapper::toResponse).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }

    public PageResponse<TransactionResponse> getAllTransactions(Pageable pageable) {
        Page<Transaction> page = transactionRepository.findAllByOrderByCreatedAtDesc(pageable);
        return new PageResponse<>(
                page.getContent().stream().map(TransactionMapper::toResponse).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }
}
