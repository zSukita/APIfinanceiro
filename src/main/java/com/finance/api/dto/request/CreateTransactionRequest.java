package com.finance.api.dto.request;

import com.finance.api.entity.Transaction;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreateTransactionRequest(
    @NotBlank(message = "Description is required")
    @Size(min = 5, max = 255, message = "Description must be between 5 and 255 characters")
    String description,
    
    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    BigDecimal amount,
    
    @NotNull(message = "Transaction type is required")
    Transaction.Type type,
    
    @NotNull(message = "Date is required")
    LocalDate date,
    
    UUID categoryId,
    
    @Size(max = 1000, message = "Notes must be at most 1000 characters")
    String notes
) {}