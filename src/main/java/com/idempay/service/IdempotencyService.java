package com.idempay.service;

import com.idempay.entity.IdempotencyKey;
import com.idempay.repository.IdempotencyKeyRepository;
import com.idempay.util.HashUtil;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class IdempotencyService {

    private final IdempotencyKeyRepository idempotencyKeyRepository;

    public IdempotencyService(IdempotencyKeyRepository idempotencyKeyRepository) {
        this.idempotencyKeyRepository = idempotencyKeyRepository;
    }

    public Optional<IdempotencyKey> checkIdempotency(Long userId, String idemKey, String requestPayload) {
        if (idemKey == null || idemKey.trim().isEmpty()) {
            return Optional.empty();
        }
        return idempotencyKeyRepository.findByUserIdAndIdemKey(userId, idemKey);
    }
}
