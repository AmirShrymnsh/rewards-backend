package com.example.rewards.service;

import com.example.rewards.dto.EarnRequest;
import com.example.rewards.dto.RedeemRequest;
import com.example.rewards.exception.InsufficientBalanceException;
import com.example.rewards.exception.NotFoundException;
import com.example.rewards.model.*;
import com.example.rewards.repository.AccountRepository;
import com.example.rewards.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RewardsServiceTest {
    
    @Mock
    private AccountRepository accountRepository;
    
    @Mock
    private TransactionRepository transactionRepository;
    
    @Mock
    private UserService userService;
    
    @Mock
    private PartnerService partnerService;
    
    @InjectMocks
    private RewardsService rewardsService;
    
    private User testUser;
    private Partner testPartner;
    private Account testAccount;
    
    @BeforeEach
    void setUp() {
        testUser = new User("Test User", "test@example.com");
        testUser.setId(UUID.randomUUID());
        
        testPartner = new Partner("Test Partner", "TEST");
        testPartner.setId(UUID.randomUUID());
        
        testAccount = new Account(testUser);
        testAccount.setId(UUID.randomUUID());
        testAccount.setBalance(1000L);
    }
    
    @Test
    void testEarnPoints_Success() {
        // Arrange
        EarnRequest request = new EarnRequest(testPartner.getId(), 150L, null, "Test earn");
        when(userService.getUserEntity(testUser.getId())).thenReturn(testUser);
        when(partnerService.getPartnerEntity(testPartner.getId())).thenReturn(testPartner);
        when(accountRepository.findByUser(testUser)).thenReturn(Optional.of(testAccount));
        when(transactionRepository.findByUserAndClientTransactionId(any(), any())).thenReturn(Optional.empty());
        
        Transaction savedTransaction = new Transaction(testUser, testPartner, TransactionType.EARN, 150L, "Test earn");
        savedTransaction.setId(UUID.randomUUID());
        when(transactionRepository.save(any(Transaction.class))).thenReturn(savedTransaction);
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);
        
        // Act
        var response = rewardsService.earnPoints(testUser.getId(), request);
        
        // Assert
        assertNotNull(response);
        assertEquals(savedTransaction.getId(), response.getTransactionId());
        assertEquals(TransactionType.EARN, response.getType());
        assertEquals(150L, response.getAmount());
        verify(accountRepository).save(argThat(account -> account.getBalance() == 1150L));
    }
    
    @Test
    void testEarnPoints_Idempotency() {
        // Arrange
        String clientTxnId = "client-txn-123";
        EarnRequest request = new EarnRequest(testPartner.getId(), 150L, clientTxnId, "Test earn");
        
        Transaction existingTransaction = new Transaction(testUser, testPartner, TransactionType.EARN, 150L, "Test earn");
        existingTransaction.setId(UUID.randomUUID());
        existingTransaction.setClientTransactionId(clientTxnId);
        
        when(userService.getUserEntity(testUser.getId())).thenReturn(testUser);
        when(partnerService.getPartnerEntity(testPartner.getId())).thenReturn(testPartner);
        when(accountRepository.findByUser(testUser)).thenReturn(Optional.of(testAccount));
        when(transactionRepository.findByUserAndClientTransactionId(testUser, clientTxnId))
            .thenReturn(Optional.of(existingTransaction));
        
        // Act
        var response = rewardsService.earnPoints(testUser.getId(), request);
        
        // Assert
        assertNotNull(response);
        assertEquals(existingTransaction.getId(), response.getTransactionId());
        // Verify no new transaction was created
        verify(transactionRepository, never()).save(any(Transaction.class));
        // Verify balance was not updated (idempotent)
        verify(accountRepository, never()).save(any(Account.class));
    }
    
    @Test
    void testRedeemPoints_Success() {
        // Arrange
        RedeemRequest request = new RedeemRequest(500L, "Test redeem");
        when(userService.getUserEntity(testUser.getId())).thenReturn(testUser);
        when(accountRepository.findByUser(testUser)).thenReturn(Optional.of(testAccount));
        
        Transaction savedTransaction = new Transaction(testUser, null, TransactionType.REDEEM, 500L, "Test redeem");
        savedTransaction.setId(UUID.randomUUID());
        when(transactionRepository.save(any(Transaction.class))).thenReturn(savedTransaction);
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);
        
        // Act
        var response = rewardsService.redeemPoints(testUser.getId(), request);
        
        // Assert
        assertNotNull(response);
        assertEquals(savedTransaction.getId(), response.getTransactionId());
        assertEquals(TransactionType.REDEEM, response.getType());
        assertEquals(500L, response.getAmount());
        verify(accountRepository).save(argThat(account -> account.getBalance() == 500L));
    }
    
    @Test
    void testRedeemPoints_InsufficientBalance() {
        // Arrange
        RedeemRequest request = new RedeemRequest(2000L, "Test redeem");
        when(userService.getUserEntity(testUser.getId())).thenReturn(testUser);
        when(accountRepository.findByUser(testUser)).thenReturn(Optional.of(testAccount));
        
        // Act & Assert
        assertThrows(InsufficientBalanceException.class, () -> {
            rewardsService.redeemPoints(testUser.getId(), request);
        });
        
        verify(transactionRepository, never()).save(any(Transaction.class));
        verify(accountRepository, never()).save(any(Account.class));
    }
    
    @Test
    void testRedeemPoints_InvalidAmount() {
        // Arrange
        RedeemRequest request = new RedeemRequest(0L, "Test redeem");
        when(userService.getUserEntity(testUser.getId())).thenReturn(testUser);
        when(accountRepository.findByUser(testUser)).thenReturn(Optional.of(testAccount));
        
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            rewardsService.redeemPoints(testUser.getId(), request);
        });
    }
    
    @Test
    void testGetBalance_Success() {
        // Arrange
        when(userService.getUserEntity(testUser.getId())).thenReturn(testUser);
        when(accountRepository.findByUser(testUser)).thenReturn(Optional.of(testAccount));
        
        // Act
        var response = rewardsService.getBalance(testUser.getId());
        
        // Assert
        assertNotNull(response);
        assertEquals(testUser.getId(), response.getUserId());
        assertEquals(1000L, response.getBalance());
    }
    
    @Test
    void testGetBalance_AccountNotFound_CreatesNew() {
        // Arrange
        when(userService.getUserEntity(testUser.getId())).thenReturn(testUser);
        when(accountRepository.findByUser(testUser)).thenReturn(Optional.empty());
        
        Account newAccount = new Account(testUser);
        newAccount.setId(UUID.randomUUID());
        newAccount.setBalance(0L);
        when(accountRepository.save(any(Account.class))).thenReturn(newAccount);
        
        // Act
        var response = rewardsService.getBalance(testUser.getId());
        
        // Assert
        assertNotNull(response);
        assertEquals(testUser.getId(), response.getUserId());
        assertEquals(0L, response.getBalance());
        verify(accountRepository).save(any(Account.class));
    }
}

