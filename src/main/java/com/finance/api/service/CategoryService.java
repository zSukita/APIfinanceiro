package com.finance.api.service;

import com.finance.api.entity.Category;
import com.finance.api.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryService {
    
    private final CategoryRepository categoryRepository;
    
    private static final List<CategoryData> DEFAULT_CATEGORIES = List.of(
        new CategoryData("Salário", Category.Type.INCOME, "#4CAF50"),
        new CategoryData("Freelance", Category.Type.INCOME, "#8BC34A"),
        new CategoryData("Investimentos", Category.Type.INCOME, "#009688"),
        new CategoryData("Outras Receitas", Category.Type.INCOME, "#03A9F4"),
        new CategoryData("Alimentação", Category.Type.EXPENSE, "#FF5722"),
        new CategoryData("Transporte", Category.Type.EXPENSE, "#FF9800"),
        new CategoryData("Moradia", Category.Type.EXPENSE, "#FFC107"),
        new CategoryData("Saúde", Category.Type.EXPENSE, "#E91E63"),
        new CategoryData("Lazer", Category.Type.EXPENSE, "#9C27B0"),
        new CategoryData("Educação", Category.Type.EXPENSE, "#3F51B5"),
        new CategoryData("Compras", Category.Type.EXPENSE, "#2196F3"),
        new CategoryData("Outras Despesas", Category.Type.EXPENSE, "#607D8B")
    );
    
    @Transactional
    public void createDefaultCategories(UUID userId) {
        for (CategoryData data : DEFAULT_CATEGORIES) {
            Category category = Category.builder()
                .name(data.name())
                .type(data.type())
                .color(data.color())
                .userId(userId)
                .isDefault(true)
                .build();
            categoryRepository.save(category);
        }
        log.info("Default categories created for user: {}", userId);
    }
    
    @Transactional(readOnly = true)
    public List<Category> findAllByUserId(UUID userId) {
        return categoryRepository.findByUserId(userId);
    }
    
    @Transactional(readOnly = true)
    public Category findByIdAndUserId(UUID id, UUID userId) {
        return categoryRepository.findByIdAndUserId(id, userId)
            .orElseThrow(() -> new com.finance.api.exception.ResourceNotFoundException(
                "Category not found with id: " + id));
    }
    
    @Transactional
    public Category createCategory(UUID userId, String name, Category.Type type, String color) {
        if (categoryRepository.existsByNameAndUserId(name, userId)) {
            throw new com.finance.api.exception.BusinessException(
                "Category with name '" + name + "' already exists");
        }
        
        Category category = Category.builder()
            .name(name)
            .type(type)
            .color(color)
            .userId(userId)
            .isDefault(false)
            .build();
        
        return categoryRepository.save(category);
    }
    
    @Transactional
    public Category updateCategory(UUID id, UUID userId, String name, Category.Type type, String color) {
        Category category = findByIdAndUserId(id, userId);
        
        if (name != null && !name.equals(category.getName())) {
            if (categoryRepository.existsByNameAndUserId(name, userId)) {
                throw new com.finance.api.exception.BusinessException(
                    "Category with name '" + name + "' already exists");
            }
            category.setName(name);
        }
        
        if (type != null) {
            category.setType(type);
        }
        
        if (color != null) {
            category.setColor(color);
        }
        
        return categoryRepository.save(category);
    }
    
    @Transactional
    public void deleteCategory(UUID id, UUID userId) {
        Category category = findByIdAndUserId(id, userId);
        
        if (categoryRepository.hasTransactions(id, userId)) {
            throw new com.finance.api.exception.BusinessException(
                "Cannot delete category with existing transactions");
        }
        
        categoryRepository.delete(category);
        log.info("Category deleted: {} for user: {}", id, userId);
    }
    
    private record CategoryData(String name, Category.Type type, String color) {}
}