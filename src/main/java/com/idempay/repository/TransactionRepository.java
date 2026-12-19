package com.idempay.repository;

import com.idempay.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Page<Transaction> findByWalletId(Long walletId, Pageable pageable);
    Page<Transaction> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @Query("SELECT COUNT(t) FROM Transaction t")
    Long countAll();

    @Query("SELECT SUM(ABS(t.amount)) FROM Transaction t")
    BigDecimal sumAbsoluteAmount();

    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.type = :type")
    Long countByType(@Param("type") TransactionType type);

    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.type = :type")
    BigDecimal sumByType(@Param("type") TransactionType type);
}
