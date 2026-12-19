package com.idempay.controller;

import com.idempay.dto.request.TransferRequest;
import com.idempay.dto.response.TransactionResponse;
import com.idempay.security.CustomUserDetailsService;
import com.idempay.service.TransferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/transfers")
@RequiredArgsConstructor
@Tag(name = "Transfers", description = "P2P transfer endpoints")
public class TransferController {

    private final TransferService transferService;
    private final CustomUserDetailsService userDetailsService;

    private Long currentUserId() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userDetailsService.getUserIdByEmail(email);
    }

    @PostMapping
    @Operation(summary = "Transfer money to another user", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<TransactionResponse> transfer(@Valid @RequestBody TransferRequest request,
                                   @RequestHeader(value = "Idempotency-Key", required = false) String idemKey) {
        Long userId = currentUserId();
        TransactionResponse response = transferService.transfer(userId, idemKey, request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
