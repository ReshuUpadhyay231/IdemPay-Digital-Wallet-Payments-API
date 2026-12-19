package com.idempay.dto.response;

import java.math.BigDecimal;

public class AdminSummaryResponse {

    private Long totalUsers;
    private BigDecimal totalVolume;
    private Long totalTransactions;
    private Long totalDeposits;

    public AdminSummaryResponse() {
    }

    public AdminSummaryResponse(Long totalUsers, BigDecimal totalVolume, Long totalTransactions, Long totalDeposits) {
        this.totalUsers = totalUsers;
        this.totalVolume = totalVolume;
        this.totalTransactions = totalTransactions;
        this.totalDeposits = totalDeposits;
    }

    public Long getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(Long totalUsers) {
        this.totalUsers = totalUsers;
    }

    public BigDecimal getTotalVolume() {
        return totalVolume;
    }

    public void setTotalVolume(BigDecimal totalVolume) {
        this.totalVolume = totalVolume;
    }

    public Long getTotalTransactions() {
        return totalTransactions;
    }

    public void setTotalTransactions(Long totalTransactions) {
        this.totalTransactions = totalTransactions;
    }

    public Long getTotalDeposits() {
        return totalDeposits;
    }

    public void setTotalDeposits(Long totalDeposits) {
        this.totalDeposits = totalDeposits;
    }
}
