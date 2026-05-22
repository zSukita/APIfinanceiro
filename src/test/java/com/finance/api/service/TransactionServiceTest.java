package com.finance.api.service;

import com.finance.api.entity.Category;
import com.finance.api.entity.Transaction;
import com.finance.api.entity.User;
import com.finance.api.exception.BusinessException;
import com.finance.api.exception.ResourceNotFoundException;
import com.finance.api.repository.CategoryRepository;
import com.finance.api.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {
    
    @Mock
    private TransactionRepository transactionRepository;
    
    @Mock
    private CategoryService categoryService;
    
    @InjectMocks
    private TransactionService transactionService;
    
    private UUID userId;
    private UUID categoryId;
    private UUID transactionId;
    
    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        categoryId = UUID.randomUUID();
        transactionId = UUID.randomUUID();
    }
    
    @Test
    void shouldCreateTransaction_WhenValidRequest() {
        var request = new com.finance.api.dto.request.CreateTransactionRequest(
            "Test transaction",
            new BigDecimal("100.00"),
            Transaction.Type.INCOME,
            LocalDate.now(),
            categoryId,
            "Notes"
        );
        
        var transaction = Transaction.builder()
            .id(transactionId)
            .userId(userId)
            .description(request.description())
            .amount(request.amount())
            .type(request.type())
            .date(request.date())
            .categoryId(request.categoryId())
            .notes(request.notes())
            .build();
        
        when(categoryService.findByIdAndUserId(categoryId, userId)).thenReturn(mock(Category.class));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);
        
        var result = transactionService.createTransaction(userId, request);
        
        assertNotNull(result);
        assertEquals(transactionId, result.getId());
        verify(transactionRepository).save(any(Transaction.class));
    }
    
    @Test
    void shouldThrowException_WhenCategoryNotFound() {
        var request = new com.finance.api.dto.request.CreateTransactionRequest(
            "Test transaction",
            new BigDecimal("100.00"),
            Transaction.Type.INCOME,
            LocalDate.now(),
            categoryId,
            null
        );
        
        when(categoryService.findByIdAndUserId(categoryId, userId))
            .thenThrow(new ResourceNotFoundException("Category not found"));
        
        assertThrows(ResourceNotFoundException.class, () -> 
            transactionService.createTransaction(userId, request));
    }
    
    @Test
    void shouldFindTransactionById_WhenExists() {
        var transaction = Transaction.builder()
            .id(transactionId)
            .userId(userId)
            .description("Test")
            .amount(new BigDecimal("100.00"))
            .type(Transaction.Type.INCOME)
            .date(LocalDate.now())
            .build();
        
        when(transactionRepository.findByIdAndUserId(transactionId, userId))
            .thenReturn(Optional.of(transaction));
        
        var result = transactionService.findById(transactionId, userId);
        
        assertNotNull(result);
        assertEquals(transactionId, result.id());
    }
    
    @Test
    void shouldThrowException_WhenTransactionNotFound() {
        when(transactionRepository.findByIdAndUserId(transactionId, userId))
            .thenReturn(Optional.empty());
        
        assertThrows(ResourceNotFoundException.class, () -> 
            transactionService.findById(transactionId, userId));
    }
    
    @Test
    void shouldDeleteTransaction_WhenExists() {
        var transaction = Transaction.builder()
            .id(transactionId)
            .userId(userId)
            .description("Test")
            .amount(new BigDecimal("100.00"))
            .type(Transaction.Type.INCOME)
            .date(LocalDate.now())
            .build();
        
        when(transactionRepository.findByIdAndUserId(transactionId, userId))
            .thenReturn(Optional.of(transaction));
        
        transactionService.deleteTransaction(transactionId, userId);
        
        verify(transactionRepository).delete(transaction);
    }
    
    @Test
    void shouldUpdateTransaction_WhenValidRequest() {
        var existingTransaction = Transaction.builder()
            .id(transactionId)
            .userId(userId)
            .description("Old description")
            .amount(new BigDecimal("50.00"))
            .type(Transaction.Type.EXPENSE)
            .date(LocalDate.now().minusDays(1))
            .build();
        
        var updateRequest = new com.finance.api.dto.request.UpdateTransactionRequest(
            "Updated description",
            new BigDecimal("75.00"),
            null,
            null,
            null,
            "Updated notes"
        );
        
        when(transactionRepository.findByIdAndUserId(transactionId, userId))
            .thenReturn(Optional.of(existingTransaction));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(i -> i.getArguments()[0]);
        
        var result = transactionService.updateTransaction(transactionId, userId, updateRequest);
        
        assertNotNull(result);
        assertEquals("Updated description", result.description());
        assertEquals(new BigDecimal("75.00"), result.amount());
        verify(transactionRepository).save(any(Transaction.class));
    }
}