package com.example.rewards.service;

import com.example.rewards.dto.UserRequest;
import com.example.rewards.exception.NotFoundException;
import com.example.rewards.model.Account;
import com.example.rewards.model.User;
import com.example.rewards.repository.AccountRepository;
import com.example.rewards.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private AccountRepository accountRepository;
    
    @InjectMocks
    private UserService userService;
    
    @Test
    void testCreateUser_Success() {
        // Arrange
        UserRequest request = new UserRequest("John Doe", "john@example.com");
        User savedUser = new User("John Doe", "john@example.com");
        savedUser.setId(UUID.randomUUID());
        
        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> {
            Account account = invocation.getArgument(0);
            account.setId(UUID.randomUUID());
            return account;
        });
        
        // Act
        var response = userService.createUser(request);
        
        // Assert
        assertNotNull(response);
        assertEquals(savedUser.getId(), response.getId());
        assertEquals("John Doe", response.getName());
        assertEquals("john@example.com", response.getEmail());
        verify(userRepository).save(any(User.class));
        verify(accountRepository).save(any(Account.class));
    }
    
    @Test
    void testCreateUser_DuplicateEmail() {
        // Arrange
        UserRequest request = new UserRequest("John Doe", "john@example.com");
        User existingUser = new User("Existing User", "john@example.com");
        
        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(existingUser));
        
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            userService.createUser(request);
        });
        
        verify(userRepository, never()).save(any(User.class));
        verify(accountRepository, never()).save(any(Account.class));
    }
    
    @Test
    void testGetUserById_Success() {
        // Arrange
        UUID userId = UUID.randomUUID();
        User user = new User("John Doe", "john@example.com");
        user.setId(userId);
        
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        
        // Act
        var response = userService.getUserById(userId);
        
        // Assert
        assertNotNull(response);
        assertEquals(userId, response.getId());
        assertEquals("John Doe", response.getName());
    }
    
    @Test
    void testGetUserById_NotFound() {
        // Arrange
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(NotFoundException.class, () -> {
            userService.getUserById(userId);
        });
    }
}

