package com.idempay.mapper;

import com.idempay.dto.response.TransactionResponse;
import com.idempay.entity.Transaction;

public class TransactionMapper {

    private TransactionMapper() {
    }

    public static TransactionResponse toResponse(Transaction t) {
        TransactionResponse resp = new TransactionResponse();
        resp.setId(t.getId());
        resp.setReferenceId(t.getReferenceId());
        resp.setCounterpartyWalletId(t.getCounterpartyWalletId());
        resp.setType(t.getType() != null ? t.getType().name() : null);
        resp.setAmount(t.getAmount());
        resp.setBalanceAfter(t.getBalanceAfter());
        resp.setStatus(t.getStatus());
        resp.setCreatedAt(t.getCreatedAt());
        return resp;
    }
}
