package com.example.rewards.integration;

import com.example.rewards.Application;
import com.example.rewards.dto.*;
import com.example.rewards.exception.InsufficientBalanceException;
import com.example.rewards.model.*;
import com.example.rewards.repository.*;
import com.example.rewards.service.PartnerService;
import com.example.rewards.service.RewardsService;
import com.example.rewards.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = Application.class)
@ActiveProfiles("test")
@Transactional
class RewardsIntegrationTest {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private PartnerService partnerService;
    
    @Autowired
    private RewardsService rewardsService;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PartnerRepository partnerRepository;
    
    @Autowired
    private AccountRepository accountRepository;
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    private User testUser;
    private Partner testPartner;
    
    @BeforeEach
    void setUp() {
        // Clean up
        transactionRepository.deleteAll();
        accountRepository.deleteAll();
        userRepository.deleteAll();
        partnerRepository.deleteAll();
        
        // Create test user
        UserRequest userRequest = new UserRequest("Integration Test User", "integration@test.com");
        UserResponse userResponse = userService.createUser(userRequest);
        testUser = userService.getUserEntity(userResponse.getId());
        
        // Create test partner
        PartnerRequest partnerRequest = new PartnerRequest("Test Partner", "TEST");
        PartnerResponse partnerResponse = partnerService.createPartner(partnerRequest);
        testPartner = partnerService.getPartnerEntity(partnerResponse.getId());
    }
    
    @Test
    void testEarnPoints_Integration() {
        // Act
        EarnRequest earnRequest = new EarnRequest(testPartner.getId(), 200L, null, "Integration test earn");
        TransactionResponse response = rewardsService.earnPoints(testUser.getId(), earnRequest);
        
        // Assert
        assertNotNull(response);
        assertEquals(TransactionType.EARN, response.getType());
        assertEquals(200L, response.getAmount());
        assertEquals(200L, response.getNewBalance());
        
        // Verify balance
        BalanceResponse balance = rewardsService.getBalance(testUser.getId());
        assertEquals(200L, balance.getBalance());
    }
    
    @Test
    void testEarnAndRedeem_Integration() {
        // Earn points
        EarnRequest earnRequest = new EarnRequest(testPartner.getId(), 1000L, null, "Initial earn");
        TransactionResponse earnResponse = rewardsService.earnPoints(testUser.getId(), earnRequest);
        assertEquals(1000L, earnResponse.getNewBalance());
        
        // Redeem points
        RedeemRequest redeemRequest = new RedeemRequest(300L, "Redeem test");
        TransactionResponse redeemResponse = rewardsService.redeemPoints(testUser.getId(), redeemRequest);
        assertEquals(700L, redeemResponse.getNewBalance());
        
        // Verify final balance
        BalanceResponse balance = rewardsService.getBalance(testUser.getId());
        assertEquals(700L, balance.getBalance());
    }
    
    @Test
    void testRedeem_InsufficientBalance_Integration() {
        // Earn some points
        EarnRequest earnRequest = new EarnRequest(testPartner.getId(), 100L, null, "Small earn");
        rewardsService.earnPoints(testUser.getId(), earnRequest);
        
        // Try to redeem more than balance
        RedeemRequest redeemRequest = new RedeemRequest(500L, "Too much");
        
        assertThrows(InsufficientBalanceException.class, () -> {
            rewardsService.redeemPoints(testUser.getId(), redeemRequest);
        });
        
        // Verify balance unchanged
        BalanceResponse balance = rewardsService.getBalance(testUser.getId());
        assertEquals(100L, balance.getBalance());
    }
    
    @Test
    void testIdempotency_Integration() {
        String clientTxnId = "idempotent-txn-123";
        
        // First earn
        EarnRequest request1 = new EarnRequest(testPartner.getId(), 500L, clientTxnId, "First");
        TransactionResponse response1 = rewardsService.earnPoints(testUser.getId(), request1);
        UUID firstTransactionId = response1.getTransactionId();
        
        // Second earn with same clientTransactionId (should return existing)
        EarnRequest request2 = new EarnRequest(testPartner.getId(), 500L, clientTxnId, "Second");
        TransactionResponse response2 = rewardsService.earnPoints(testUser.getId(), request2);
        
        // Should be the same transaction
        assertEquals(firstTransactionId, response2.getTransactionId());
        
        // Balance should only reflect one transaction
        BalanceResponse balance = rewardsService.getBalance(testUser.getId());
        assertEquals(500L, balance.getBalance());
        
        // Verify only one transaction exists
        Page<TransactionResponse> transactions = rewardsService.getTransactionHistory(
            testUser.getId(), 
            org.springframework.data.domain.PageRequest.of(0, 10)
        );
        assertEquals(1, transactions.getTotalElements());
    }
    
    @Test
    void testTransactionHistory_Integration() {
        // Create multiple transactions
        rewardsService.earnPoints(testUser.getId(), 
            new EarnRequest(testPartner.getId(), 100L, null, "First"));
        rewardsService.earnPoints(testUser.getId(), 
            new EarnRequest(testPartner.getId(), 200L, null, "Second"));
        rewardsService.redeemPoints(testUser.getId(), 
            new RedeemRequest(50L, "Redeem"));
        
        // Get transaction history
        Page<TransactionResponse> history = rewardsService.getTransactionHistory(
            testUser.getId(),
            org.springframework.data.domain.PageRequest.of(0, 10)
        );
        
        assertEquals(3, history.getTotalElements());
        // Should be ordered by created_at DESC (newest first)
        assertEquals(TransactionType.REDEEM, history.getContent().get(0).getType());
        assertEquals(TransactionType.EARN, history.getContent().get(1).getType());
        assertEquals(TransactionType.EARN, history.getContent().get(2).getType());
    }
}

