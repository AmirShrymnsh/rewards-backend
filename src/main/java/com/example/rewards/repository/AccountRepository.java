package com.example.rewards.repository;

import com.example.rewards.model.Account;
import com.example.rewards.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AccountRepository extends JpaRepository<Account, UUID> {
    Optional<Account> findByUser(User user);
    Optional<Account> findByUserId(UUID userId);
}

