package com.example.rewards.service;

import com.example.rewards.dto.*;
import com.example.rewards.exception.InsufficientBalanceException;
import com.example.rewards.exception.NotFoundException;
import com.example.rewards.model.*;
import com.example.rewards.repository.AccountRepository;
import com.example.rewards.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class RewardsService {
    
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final UserService userService;
    private final PartnerService partnerService;
    
    @Autowired
    public RewardsService(AccountRepository accountRepository,
                         TransactionRepository transactionRepository,
                         UserService userService,
                         PartnerService partnerService) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.userService = userService;
        this.partnerService = partnerService;
    }
    
    /**
     * Award points to a user.
     * Implements idempotency: if clientTransactionId is provided and already exists
     * for this user, returns the existing transaction without creating a duplicate.
     */
    @Transactional
    public TransactionResponse earnPoints(UUID userId, EarnRequest request) {
        // Validate user exists
        User user = userService.getUserEntity(userId);
        
        // Validate partner exists
        Partner partner = partnerService.getPartnerEntity(request.getPartnerId());
        
        // Idempotency check: if clientTransactionId is provided, check for existing transaction
        // If found, return the existing transaction without creating a duplicate
        if (request.getClientTransactionId() != null && !request.getClientTransactionId().trim().isEmpty()) {
            var existingTransactionOpt = transactionRepository.findByUserAndClientTransactionId(user, request.getClientTransactionId());
            if (existingTransactionOpt.isPresent()) {
                Transaction existingTransaction = existingTransactionOpt.get();
                Account account = accountRepository.findByUser(user)
                    .orElseThrow(() -> new NotFoundException("Account not found for user: " + userId));
                // Return existing transaction - this is the idempotent behavior
                return toTransactionResponse(existingTransaction, account.getBalance());
            }
        }
        
        // Get or create account
        Account account = accountRepository.findByUser(user)
            .orElseGet(() -> {
                Account newAccount = new Account(user);
                return accountRepository.save(newAccount);
            });
        
        // Create transaction
        Transaction transaction = new Transaction(
            user,
            partner,
            TransactionType.EARN,
            request.getAmount(),
            request.getDescription()
        );
        transaction.setClientTransactionId(request.getClientTransactionId());
        transaction = transactionRepository.save(transaction);
        
        // Update account balance
        account.setBalance(account.getBalance() + request.getAmount());
        account = accountRepository.save(account);
        
        return toTransactionResponse(transaction, account.getBalance());
    }
    
    /**
     * Redeem points from a user's account.
     * Validates that the user has sufficient balance before allowing redemption.
     */
    @Transactional
    public TransactionResponse redeemPoints(UUID userId, RedeemRequest request) {
        // Validate user exists
        User user = userService.getUserEntity(userId);
        
        // Validate amount is positive (already validated by DTO, but double-check)
        if (request.getAmount() <= 0) {
            throw new IllegalArgumentException("Redemption amount must be positive");
        }
        
        // Get account
        Account account = accountRepository.findByUser(user)
            .orElseThrow(() -> new NotFoundException("Account not found for user: " + userId));
        
        // Check sufficient balance
        if (account.getBalance() < request.getAmount()) {
            throw new InsufficientBalanceException(
                String.format("Insufficient balance. Current balance: %d, requested: %d", 
                    account.getBalance(), request.getAmount())
            );
        }
        
        // Create transaction (no partner for redemptions)
        Transaction transaction = new Transaction(
            user,
            null, // No partner for redemptions
            TransactionType.REDEEM,
            request.getAmount(),
            request.getDescription()
        );
        transaction = transactionRepository.save(transaction);
        
        // Update account balance
        account.setBalance(account.getBalance() - request.getAmount());
        account = accountRepository.save(account);
        
        return toTransactionResponse(transaction, account.getBalance());
    }
    
    /**
     * Get the current balance for a user.
     */
    public BalanceResponse getBalance(UUID userId) {
        User user = userService.getUserEntity(userId);
        
        Account account = accountRepository.findByUser(user)
            .orElseGet(() -> {
                // If account doesn't exist, create one with zero balance
                Account newAccount = new Account(user);
                return accountRepository.save(newAccount);
            });
        
        return new BalanceResponse(userId, account.getBalance());
    }
    
    /**
     * Get paginated transaction history for a user.
     */
    public Page<TransactionResponse> getTransactionHistory(UUID userId, Pageable pageable) {
        User user = userService.getUserEntity(userId);
        
        Page<Transaction> transactions = transactionRepository.findByUserOrderByCreatedAtDesc(user, pageable);
        
        return transactions.map(txn -> {
            Account account = accountRepository.findByUser(user)
                .orElse(new Account(user)); // Fallback, shouldn't happen
            // Note: newBalance in history is the balance after this transaction
            // For simplicity, we'll show the current balance, but in production you might
            // want to store balance snapshot in the transaction
            return toTransactionResponse(txn, account.getBalance());
        });
    }
    
    private TransactionResponse toTransactionResponse(Transaction transaction, Long currentBalance) {
        return new TransactionResponse(
            transaction.getId(),
            transaction.getUser().getId(),
            transaction.getPartner() != null ? transaction.getPartner().getId() : null,
            transaction.getPartner() != null ? transaction.getPartner().getName() : null,
            transaction.getType(),
            transaction.getAmount(),
            transaction.getDescription(),
            transaction.getCreatedAt(),
            currentBalance
        );
    }
}

