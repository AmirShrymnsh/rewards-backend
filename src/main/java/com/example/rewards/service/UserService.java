package com.example.rewards.service;

import com.example.rewards.dto.UserRequest;
import com.example.rewards.dto.UserResponse;
import com.example.rewards.exception.NotFoundException;
import com.example.rewards.model.Account;
import com.example.rewards.model.User;
import com.example.rewards.repository.AccountRepository;
import com.example.rewards.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UserService {
    
    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    
    @Autowired
    public UserService(UserRepository userRepository, AccountRepository accountRepository) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
    }
    
    @Transactional
    public UserResponse createUser(UserRequest request) {
        // Check if email already exists
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already exists: " + request.getEmail());
        }
        
        User user = new User(request.getName(), request.getEmail());
        user = userRepository.save(user);
        
        // Create account for the user with zero balance
        Account account = new Account(user);
        accountRepository.save(account);
        
        return toUserResponse(user);
    }
    
    public UserResponse getUserById(UUID userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new NotFoundException("User not found with id: " + userId));
        return toUserResponse(user);
    }
    
    public User getUserEntity(UUID userId) {
        return userRepository.findById(userId)
            .orElseThrow(() -> new NotFoundException("User not found with id: " + userId));
    }
    
    private UserResponse toUserResponse(User user) {
        return new UserResponse(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getCreatedAt()
        );
    }
}

