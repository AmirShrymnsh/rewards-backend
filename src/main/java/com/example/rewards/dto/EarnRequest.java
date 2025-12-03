package com.example.rewards.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.UUID;

public class EarnRequest {
    
    @NotNull(message = "Partner ID is required")
    private UUID partnerId;
    
    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    private Long amount;
    
    private String clientTransactionId;
    
    private String description;
    
    public EarnRequest() {}
    
    public EarnRequest(UUID partnerId, Long amount, String clientTransactionId, String description) {
        this.partnerId = partnerId;
        this.amount = amount;
        this.clientTransactionId = clientTransactionId;
        this.description = description;
    }
    
    public UUID getPartnerId() {
        return partnerId;
    }
    
    public void setPartnerId(UUID partnerId) {
        this.partnerId = partnerId;
    }
    
    public Long getAmount() {
        return amount;
    }
    
    public void setAmount(Long amount) {
        this.amount = amount;
    }
    
    public String getClientTransactionId() {
        return clientTransactionId;
    }
    
    public void setClientTransactionId(String clientTransactionId) {
        this.clientTransactionId = clientTransactionId;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
}

