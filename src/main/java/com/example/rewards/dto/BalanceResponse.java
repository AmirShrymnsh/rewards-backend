package com.example.rewards.dto;

import java.util.UUID;

public class BalanceResponse {
    private UUID userId;
    private Long balance;
    
    public BalanceResponse() {}
    
    public BalanceResponse(UUID userId, Long balance) {
        this.userId = userId;
        this.balance = balance;
    }
    
    public UUID getUserId() {
        return userId;
    }
    
    public void setUserId(UUID userId) {
        this.userId = userId;
    }
    
    public Long getBalance() {
        return balance;
    }
    
    public void setBalance(Long balance) {
        this.balance = balance;
    }
}

