package com.finance.api.service;

import com.finance.api.entity.Category;
import com.finance.api.entity.User;
import com.finance.api.exception.BusinessException;
import com.finance.api.exception.ResourceNotFoundException;
import com.finance.api.repository.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {
    
    @Mock
    private CategoryRepository categoryRepository;
    
    @InjectMocks
    private CategoryService categoryService;
    
    private UUID userId;
    private UUID categoryId;
    
    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        categoryId = UUID.randomUUID();
    }
    
    @Test
    void shouldCreateCategory_WhenValidRequest() {
        var category = Category.builder()
            .id(categoryId)
            .userId(userId)
            .name("Test Category")
            .type(Category.Type.EXPENSE)
            .color("#FF5733")
            .isDefault(false)
            .build();
        
        when(categoryRepository.existsByNameAndUserId("Test Category", userId)).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenReturn(category);
        
        var result = categoryService.createCategory(userId, "Test Category", Category.Type.EXPENSE, "#FF5733");
        
        assertNotNull(result);
        assertEquals("Test Category", result.getName());
        verify(categoryRepository).save(any(Category.class));
    }
    
    @Test
    void shouldThrowException_WhenCategoryNameAlreadyExists() {
        when(categoryRepository.existsByNameAndUserId("Existing Category", userId)).thenReturn(true);
        
        assertThrows(BusinessException.class, () -> 
            categoryService.createCategory(userId, "Existing Category", Category.Type.EXPENSE, "#FF5733"));
    }
    
    @Test
    void shouldFindCategoryById_WhenExists() {
        var category = Category.builder()
            .id(categoryId)
            .userId(userId)
            .name("Test Category")
            .type(Category.Type.EXPENSE)
            .color("#FF5733")
            .build();
        
        when(categoryRepository.findByIdAndUserId(categoryId, userId))
            .thenReturn(Optional.of(category));
        
        var result = categoryService.findByIdAndUserId(categoryId, userId);
        
        assertNotNull(result);
        assertEquals(categoryId, result.getId());
    }
    
    @Test
    void shouldThrowException_WhenCategoryNotFound() {
        when(categoryRepository.findByIdAndUserId(categoryId, userId))
            .thenReturn(Optional.empty());
        
        assertThrows(ResourceNotFoundException.class, () -> 
            categoryService.findByIdAndUserId(categoryId, userId));
    }
    
    @Test
    void shouldDeleteCategory_WhenNoTransactions() {
        var category = Category.builder()
            .id(categoryId)
            .userId(userId)
            .name("Test Category")
            .type(Category.Type.EXPENSE)
            .color("#FF5733")
            .build();
        
        when(categoryRepository.findByIdAndUserId(categoryId, userId))
            .thenReturn(Optional.of(category));
        when(categoryRepository.hasTransactions(categoryId, userId)).thenReturn(false);
        
        categoryService.deleteCategory(categoryId, userId);
        
        verify(categoryRepository).delete(category);
    }
    
    @Test
    void shouldThrowException_WhenCategoryHasTransactions() {
        var category = Category.builder()
            .id(categoryId)
            .userId(userId)
            .name("Test Category")
            .type(Category.Type.EXPENSE)
            .color("#FF5733")
            .build();
        
        when(categoryRepository.findByIdAndUserId(categoryId, userId))
            .thenReturn(Optional.of(category));
        when(categoryRepository.hasTransactions(categoryId, userId)).thenReturn(true);
        
        assertThrows(BusinessException.class, () -> 
            categoryService.deleteCategory(categoryId, userId));
    }
    
    @Test
    void shouldUpdateCategory_WhenValidRequest() {
        var existingCategory = Category.builder()
            .id(categoryId)
            .userId(userId)
            .name("Old Name")
            .type(Category.Type.EXPENSE)
            .color("#FF5733")
            .build();
        
        when(categoryRepository.findByIdAndUserId(categoryId, userId))
            .thenReturn(Optional.of(existingCategory));
        when(categoryRepository.save(any(Category.class))).thenAnswer(i -> i.getArguments()[0]);
        
        var result = categoryService.updateCategory(categoryId, userId, "New Name", null, null);
        
        assertNotNull(result);
        assertEquals("New Name", result.getName());
        verify(categoryRepository).save(any(Category.class));
    }
}