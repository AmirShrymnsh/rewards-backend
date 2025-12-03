package com.example.rewards.repository;

import com.example.rewards.model.Transaction;
import com.example.rewards.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    Page<Transaction> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);
    Page<Transaction> findByUserIdOrderByCreatedAtDesc(UUID userId, Pageable pageable);
    
    // For idempotency check: find transaction by user and clientTransactionId
    Optional<Transaction> findByUserAndClientTransactionId(User user, String clientTransactionId);
}

