package com.finance.api.dto.request;

import com.finance.api.entity.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateCategoryRequest(
    @Size(min = 2, max = 100, message = "Category name must be between 2 and 100 characters")
    String name,
    
    Category.Type type,
    
    @Size(max = 7, message = "Color must be a valid hex color (e.g., #FF5733)")
    String color
) {}