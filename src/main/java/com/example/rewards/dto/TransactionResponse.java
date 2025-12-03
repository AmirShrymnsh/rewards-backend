package com.example.rewards.dto;

import com.example.rewards.model.TransactionType;
import java.time.LocalDateTime;
import java.util.UUID;

public class TransactionResponse {
    private UUID transactionId;
    private UUID userId;
    private UUID partnerId;
    private String partnerName;
    private TransactionType type;
    private Long amount;
    private String description;
    private LocalDateTime timestamp;
    private Long newBalance;
    
    public TransactionResponse() {}
    
    public TransactionResponse(UUID transactionId, UUID userId, UUID partnerId, String partnerName,
                             TransactionType type, Long amount, String description, 
                             LocalDateTime timestamp, Long newBalance) {
        this.transactionId = transactionId;
        this.userId = userId;
        this.partnerId = partnerId;
        this.partnerName = partnerName;
        this.type = type;
        this.amount = amount;
        this.description = description;
        this.timestamp = timestamp;
        this.newBalance = newBalance;
    }
    
    public UUID getTransactionId() {
        return transactionId;
    }
    
    public void setTransactionId(UUID transactionId) {
        this.transactionId = transactionId;
    }
    
    public UUID getUserId() {
        return userId;
    }
    
    public void setUserId(UUID userId) {
        this.userId = userId;
    }
    
    public UUID getPartnerId() {
        return partnerId;
    }
    
    public void setPartnerId(UUID partnerId) {
        this.partnerId = partnerId;
    }
    
    public String getPartnerName() {
        return partnerName;
    }
    
    public void setPartnerName(String partnerName) {
        this.partnerName = partnerName;
    }
    
    public TransactionType getType() {
        return type;
    }
    
    public void setType(TransactionType type) {
        this.type = type;
    }
    
    public Long getAmount() {
        return amount;
    }
    
    public void setAmount(Long amount) {
        this.amount = amount;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public Long getNewBalance() {
        return newBalance;
    }
    
    public void setNewBalance(Long newBalance) {
        this.newBalance = newBalance;
    }
}

