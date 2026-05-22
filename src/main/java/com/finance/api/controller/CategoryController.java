package com.finance.api.controller;

import com.finance.api.dto.request.CreateCategoryRequest;
import com.finance.api.dto.request.UpdateCategoryRequest;
import com.finance.api.dto.response.CategoryResponse;
import com.finance.api.entity.Category;
import com.finance.api.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
public class CategoryController {
    
    private final CategoryService categoryService;
    
    @GetMapping
    public ResponseEntity<List<CategoryResponse>> listCategories(@AuthenticationPrincipal Jwt jwt) {
        UUID userId = getUserIdFromJwt(jwt);
        List<Category> categories = categoryService.findAllByUserId(userId);
        List<CategoryResponse> responses = categories.stream()
            .map(CategoryResponse::from)
            .toList();
        return ResponseEntity.ok(responses);
    }
    
    @PostMapping
    public ResponseEntity<CategoryResponse> createCategory(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateCategoryRequest request) {
        
        UUID userId = getUserIdFromJwt(jwt);
        Category category = categoryService.createCategory(
            userId, request.name(), request.type(), request.color());
        
        log.info("Category created: {} by user: {}", category.getId(), userId);
        
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(CategoryResponse.from(category));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse> updateCategory(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateCategoryRequest request) {
        
        UUID userId = getUserIdFromJwt(jwt);
        
        Category category = categoryService.updateCategory(
            id, userId, request.name(), request.type(), request.color());
        
        log.info("Category updated: {} by user: {}", id, userId);
        
        return ResponseEntity.ok(CategoryResponse.from(category));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id) {
        
        UUID userId = getUserIdFromJwt(jwt);
        categoryService.deleteCategory(id, userId);
        
        log.info("Category deleted: {} by user: {}", id, userId);
        
        return ResponseEntity.noContent().build();
    }
    
    private UUID getUserIdFromJwt(Jwt jwt) {
        if (jwt == null || jwt.getClaimAsString("sub") == null) {
            throw new IllegalArgumentException("User not authenticated");
        }
        return UUID.fromString(jwt.getClaimAsString("sub"));
    }
}