package com.finance.api.service;

import com.finance.api.entity.User;
import com.finance.api.exception.BusinessException;
import com.finance.api.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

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
    private PasswordEncoder passwordEncoder;
    
    @Mock
    private CategoryService categoryService;
    
    @InjectMocks
    private UserService userService;
    
    private UUID userId;
    
    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
    }
    
    @Test
    void shouldCreateUser_WhenEmailNotExists() {
        var request = new com.finance.api.dto.request.RegisterRequest(
            "John Doe",
            "john@example.com",
            "password123"
        );
        
        var user = User.builder()
            .id(userId)
            .name(request.name())
            .email(request.email())
            .password("encodedPassword")
            .role(User.Role.USER)
            .build();
        
        when(userRepository.existsByEmail(request.email())).thenReturn(false);
        when(passwordEncoder.encode(request.password())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);
        
        var result = userService.createUser(request);
        
        assertNotNull(result);
        assertEquals("John Doe", result.getName());
        assertEquals("john@example.com", result.getEmail());
        verify(userRepository).save(any(User.class));
        verify(categoryService).createDefaultCategories(userId);
    }
    
    @Test
    void shouldThrowException_WhenEmailAlreadyExists() {
        var request = new com.finance.api.dto.request.RegisterRequest(
            "John Doe",
            "john@example.com",
            "password123"
        );
        
        when(userRepository.existsByEmail(request.email())).thenReturn(true);
        
        assertThrows(BusinessException.class, () -> userService.createUser(request));
    }
    
    @Test
    void shouldFindUserById_WhenExists() {
        var user = User.builder()
            .id(userId)
            .name("John Doe")
            .email("john@example.com")
            .password("encodedPassword")
            .role(User.Role.USER)
            .build();
        
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        
        var result = userService.getUserById(userId);
        
        assertNotNull(result);
        assertEquals(userId, result.getId());
    }
    
    @Test
    void shouldThrowException_WhenUserNotFound() {
        when(userRepository.findById(userId)).thenReturn(Optional.empty());
        
        assertThrows(com.finance.api.exception.ResourceNotFoundException.class, () -> 
            userService.getUserById(userId));
    }
}