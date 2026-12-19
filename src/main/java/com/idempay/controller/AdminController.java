package com.idempay.controller;

import com.idempay.dto.response.AdminSummaryResponse;
import com.idempay.dto.response.TransactionResponse;
import com.idempay.dto.response.PageResponse;
import com.idempay.service.AdminReportService;
import com.idempay.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Admin operations")
public class AdminController {

    private final AdminReportService adminReportService;
    private final TransactionService transactionService;

    @Operation(summary = "Get admin summary", tags = {"Admin"})
    @GetMapping("/summary")
    @PreAuthorize("hasRole('ADMIN')")
    public AdminSummaryResponse getSummary() {
        return adminReportService.getSummary();
    }

    @Operation(summary = "Get all transactions", tags = {"Admin"})
    @GetMapping("/transactions")
    @PreAuthorize("hasRole('ADMIN')")
    public PageResponse<TransactionResponse> getAllTransactions(Pageable pageable) {
        return transactionService.getAllTransactions(pageable);
    }

    @Operation(summary = "Get user list", tags = {"Admin"})
    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public PageResponse<?> getUsers(Pageable pageable) {
        // Implementation would go here
        return new PageResponse<>(List.of(), 0, 10, 0, 0, true);
    }
}