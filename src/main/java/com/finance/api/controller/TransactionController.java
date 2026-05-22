package com.finance.api.controller;

import com.finance.api.dto.request.CreateTransactionRequest;
import com.finance.api.dto.request.TransactionFilterRequest;
import com.finance.api.dto.request.UpdateTransactionRequest;
import com.finance.api.dto.response.PageResponse;
import com.finance.api.dto.response.TransactionResponse;
import com.finance.api.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
public class TransactionController {
    
    private final TransactionService transactionService;
    
    @GetMapping
    public ResponseEntity<PageResponse<TransactionResponse>> listTransactions(
            @AuthenticationPrincipal Jwt jwt,
            @ModelAttribute TransactionFilterRequest filter) {
        
        UUID userId = getUserIdFromJwt(jwt);
        
        PageResponse<TransactionResponse> response = transactionService.findAllByUserId(
            userId,
            filter.type(),
            filter.categoryId(),
            filter.startDate(),
            filter.endDate(),
            filter.getPage(),
            filter.getSize(),
            filter.getSortBy(),
            filter.getDirection()
        );
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponse> getTransaction(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id) {
        
        UUID userId = getUserIdFromJwt(jwt);
        TransactionResponse response = transactionService.findById(id, userId);
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping
    public ResponseEntity<TransactionResponse> createTransaction(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateTransactionRequest request) {
        
        UUID userId = getUserIdFromJwt(jwt);
        var transaction = transactionService.createTransaction(userId, request);
        
        log.info("Transaction created: {} by user: {}", transaction.getId(), userId);
        
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(TransactionResponse.from(transaction, null));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<TransactionResponse> updateTransaction(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTransactionRequest request) {
        
        UUID userId = getUserIdFromJwt(jwt);
        TransactionResponse response = transactionService.updateTransaction(id, userId, request);
        
        log.info("Transaction updated: {} by user: {}", id, userId);
        
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransaction(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id) {
        
        UUID userId = getUserIdFromJwt(jwt);
        transactionService.deleteTransaction(id, userId);
        
        log.info("Transaction deleted: {} by user: {}", id, userId);
        
        return ResponseEntity.noContent().build();
    }
    
    private UUID getUserIdFromJwt(Jwt jwt) {
        if (jwt == null || jwt.getClaimAsString("sub") == null) {
            throw new IllegalArgumentException("User not authenticated");
        }
        return UUID.fromString(jwt.getClaimAsString("sub"));
    }
}