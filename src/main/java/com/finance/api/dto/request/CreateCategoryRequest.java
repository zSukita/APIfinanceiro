package com.finance.api.dto.request;

import com.finance.api.entity.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateCategoryRequest(
    @NotBlank(message = "Category name is required")
    @Size(min = 2, max = 100, message = "Category name must be between 2 and 100 characters")
    String name,
    
    @NotNull(message = "Category type is required")
    Category.Type type,
    
    @NotBlank(message = "Color is required")
    @Size(max = 7, message = "Color must be a valid hex color (e.g., #FF5733)")
    String color
) {}