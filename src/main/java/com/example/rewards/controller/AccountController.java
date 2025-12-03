package com.example.rewards.controller;

import com.example.rewards.dto.*;
import com.example.rewards.service.RewardsService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users/{userId}")
public class AccountController {
    
    private final RewardsService rewardsService;
    
    @Autowired
    public AccountController(RewardsService rewardsService) {
        this.rewardsService = rewardsService;
    }
    
    @PostMapping("/earn")
    public ResponseEntity<TransactionResponse> earnPoints(
            @PathVariable UUID userId,
            @Valid @RequestBody EarnRequest request) {
        TransactionResponse response = rewardsService.earnPoints(userId, request);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/redeem")
    public ResponseEntity<TransactionResponse> redeemPoints(
            @PathVariable UUID userId,
            @Valid @RequestBody RedeemRequest request) {
        TransactionResponse response = rewardsService.redeemPoints(userId, request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/balance")
    public ResponseEntity<BalanceResponse> getBalance(@PathVariable UUID userId) {
        BalanceResponse response = rewardsService.getBalance(userId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/transactions")
    public ResponseEntity<Page<TransactionResponse>> getTransactionHistory(
            @PathVariable UUID userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<TransactionResponse> response = rewardsService.getTransactionHistory(userId, pageable);
        return ResponseEntity.ok(response);
    }
}

