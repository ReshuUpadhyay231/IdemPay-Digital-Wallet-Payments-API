package com.idempay.controller;

import com.idempay.dto.response.PageResponse;
import com.idempay.dto.response.TransactionResponse;
import com.idempay.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
@Tag(name = "Transactions", description = "Transaction history endpoints")
public class TransactionController {

    private final TransactionService transactionService;

    @GetMapping
    @Operation(summary = "Get paginated transaction history for current user")
    public PageResponse<TransactionResponse> getTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to) {

        Long userId = Long.parseLong(SecurityContextHolder.getContext().getAuthentication().getDetails().toString());
        PageRequest pageable = PageRequest.of(page, size);
        return transactionService.getUserTransactions(userId, pageable, type, from, to);
    }
}
