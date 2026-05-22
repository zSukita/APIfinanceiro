package com.finance.api.dto.response;

import com.finance.api.entity.Transaction;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record TransactionResponse(
    UUID id,
    String description,
    BigDecimal amount,
    String type,
    LocalDate date,
    UUID categoryId,
    String categoryName,
    String notes,
    UUID userId,
    java.time.Instant createdAt
) {
    public static TransactionResponse from(Transaction transaction, String categoryName) {
        return new TransactionResponse(
            transaction.getId(),
            transaction.getDescription(),
            transaction.getAmount(),
            transaction.getType().name(),
            transaction.getDate(),
            transaction.getCategoryId(),
            categoryName,
            transaction.getNotes(),
            transaction.getUserId(),
            transaction.getCreatedAt()
        );
    }
}