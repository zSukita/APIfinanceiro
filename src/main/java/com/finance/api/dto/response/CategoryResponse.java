package com.finance.api.dto.response;

import com.finance.api.entity.Category;
import java.time.Instant;
import java.util.UUID;

public record CategoryResponse(
    UUID id,
    String name,
    String type,
    String color,
    boolean isDefault,
    Instant createdAt
) {
    public static CategoryResponse from(Category category) {
        return new CategoryResponse(
            category.getId(),
            category.getName(),
            category.getType().name(),
            category.getColor(),
            category.getIsDefault() != null && category.getIsDefault(),
            category.getCreatedAt()
        );
    }
}