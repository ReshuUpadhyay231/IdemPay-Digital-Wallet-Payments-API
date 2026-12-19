package com.idempay.controller;

import com.idempay.dto.request.TopUpRequest;
import com.idempay.dto.response.WalletResponse;
import com.idempay.security.CustomUserDetailsService;
import com.idempay.service.WalletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/wallet")
@Tag(name = "Wallet", description = "Wallet operations")
public class WalletController {

    private final WalletService walletService;
    private final CustomUserDetailsService userDetailsService;

    public WalletController(WalletService walletService, CustomUserDetailsService userDetailsService) {
        this.walletService = walletService;
        this.userDetailsService = userDetailsService;
    }

    private Long currentUserId() {
        String email = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName();
        return userDetailsService.getUserIdByEmail(email);
    }

    @GetMapping
    @Operation(summary = "Get current user's wallet balance", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<WalletResponse> getWallet() {
        WalletResponse response = walletService.getWalletByUserId(currentUserId());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/top-up")
    @Operation(summary = "Add money to wallet", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<WalletResponse> topUp(@Valid @RequestBody TopUpRequest request) {
        WalletResponse response = walletService.topUp(currentUserId(), request.getAmount());
        return ResponseEntity.ok(response);
    }
}
