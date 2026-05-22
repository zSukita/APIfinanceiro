package com.finance.api.service;

import com.finance.api.entity.RefreshToken;
import com.finance.api.entity.User;
import com.finance.api.repository.RefreshTokenRepository;
import com.finance.api.repository.UserRepository;
import com.finance.api.security.JwtService;
import com.finance.api.dto.response.AuthResponse;
import com.finance.api.exception.BusinessException;
import com.finance.api.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    
    @Value("${security.jwt.access-token-expiration}")
    private long accessTokenExpiration;
    
    @Value("${security.jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;
    
    @Transactional
    public AuthResponse register(String name, String email, String password) {
        if (userRepository.existsByEmail(email)) {
            throw new BusinessException("Email already registered");
        }
        
        User user = User.builder()
            .name(name)
            .email(email)
            .password(passwordEncoder.encode(password))
            .role(User.Role.USER)
            .build();
        
        user = userRepository.save(user);
        log.info("User registered: {}", user.getEmail());
        
        return generateAuthResponse(user, null);
    }
    
    @Transactional
    public AuthResponse login(String email, String password, String ipAddress) {
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(email, password));
        
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        return generateAuthResponse(user, ipAddress);
    }
    
    @Transactional
    public AuthResponse refreshToken(String refreshTokenValue, String ipAddress) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(refreshTokenValue)
            .orElseThrow(() -> new BusinessException("Invalid refresh token"));
        
        if (refreshToken.isExpired() || refreshToken.isRevoked()) {
            refreshTokenRepository.revokeByToken(refreshTokenValue);
            throw new BusinessException("Refresh token expired or revoked");
        }
        
        User user = userRepository.findById(refreshToken.getUserId())
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        refreshTokenRepository.delete(refreshToken);
        
        return generateAuthResponse(user, ipAddress);
    }
    
    @Transactional
    public void logout(String refreshTokenValue) {
        if (refreshTokenValue != null && !refreshTokenValue.isEmpty()) {
            refreshTokenRepository.revokeByToken(refreshTokenValue);
            log.info("Refresh token revoked");
        }
    }
    
    @Transactional
    public void logoutAll(UUID userId) {
        refreshTokenRepository.revokeAllByUserId(userId);
        log.info("All refresh tokens revoked for user: {}", userId);
    }
    
    private AuthResponse generateAuthResponse(User user, String ipAddress) {
        String accessToken = jwtService.generateAccessToken(user);
        String refreshTokenValue = jwtService.generateRefreshToken(user);
        
        RefreshToken refreshToken = RefreshToken.builder()
            .token(refreshTokenValue)
            .userId(user.getId())
            .expiresAt(Instant.now().plusMillis(refreshTokenExpiration))
            .ipAddress(ipAddress)
            .build();
        
        refreshTokenRepository.save(refreshToken);
        
        log.info("Authentication successful for user: {}", user.getEmail());
        
        return AuthResponse.of(accessToken, refreshTokenValue, accessTokenExpiration / 1000, user);
    }
}