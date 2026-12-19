package com.idempay.service;

import com.idempay.dto.response.AdminSummaryResponse;
import com.idempay.dto.response.PageResponse;
import com.idempay.dto.response.TransactionResponse;
import com.idempay.entity.Transaction;
import com.idempay.entity.TransactionType;
import com.idempay.mapper.TransactionMapper;
import com.idempay.repository.TransactionRepository;
import com.idempay.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminReportService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    public AdminReportService(TransactionRepository transactionRepository, UserRepository userRepository) {
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public AdminSummaryResponse getSummary() {
        Long totalUsers = userRepository.count();
        BigDecimal totalVolume = transactionRepository.sumAbsoluteAmount();
        Long totalTransactions = transactionRepository.countAll();
        Long totalDeposits = transactionRepository.sumByType(TransactionType.TOP_UP);

        return new AdminSummaryResponse(totalUsers, totalVolume, totalTransactions, totalDeposits);
    }

    @Transactional(readOnly = true)
    public PageResponse<TransactionResponse> getAllTransactions(PageRequest pageable) {
        Page<Transaction> page = transactionRepository.findAllByOrderByCreatedAtDesc(pageable);
        return new PageResponse<>(
                page.getContent().stream().map(TransactionMapper::toResponse).collect(Collectors.toList()),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }
}