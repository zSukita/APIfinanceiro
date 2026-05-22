package com.finance.api.service;

import com.finance.api.dto.request.RegisterRequest;
import com.finance.api.dto.response.AuthResponse;
import com.finance.api.dto.response.UserResponse;
import com.finance.api.entity.User;
import com.finance.api.exception.ResourceNotFoundException;
import com.finance.api.exception.BusinessException;
import com.finance.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CategoryService categoryService;
    
    @Transactional
    public User createUser(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            log.warn("Registration attempt with existing email: {}", request.email());
            throw new BusinessException("Email already registered");
        }
        
        User user = User.builder()
            .name(request.name())
            .email(request.email())
            .password(passwordEncoder.encode(request.password()))
            .role(User.Role.USER)
            .build();
        
        user = userRepository.save(user);
        log.info("User created successfully: {}", user.getEmail());
        
        categoryService.createDefaultCategories(user.getId());
        
        return user;
    }
    
    @Transactional(readOnly = true)
    public User getUserById(UUID id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }
    
    @Transactional(readOnly = true)
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }
    
    @Transactional(readOnly = true)
    public UserResponse getUserProfile(UUID userId) {
        User user = getUserById(userId);
        return UserResponse.from(user);
    }
    
    @Transactional
    public void deleteUser(UUID userId) {
        userRepository.deleteById(userId);
        log.info("User deleted: {}", userId);
    }
}