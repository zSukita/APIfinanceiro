package com.finance.api.dto.response;

import com.finance.api.entity.Category;
import java.math.BigDecimal;
import java.util.UUID;

public record CategorySummaryDto(
    UUID categoryId,
    String categoryName,
    String categoryType,
    BigDecimal totalAmount
) {
    public static CategorySummaryDto from(Object[] row) {
        return new CategorySummaryDto(
            (UUID) row[0],
            (String) row[1],
            row[2] != null ? Category.Type.valueOf((String) row[2]).name() : null,
            (BigDecimal) row[3]
        );
    }
}