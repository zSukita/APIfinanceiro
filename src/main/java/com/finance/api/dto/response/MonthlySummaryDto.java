package com.finance.api.dto.response;

import java.math.BigDecimal;

public record MonthlySummaryDto(
    Integer year,
    Integer month,
    BigDecimal totalIncome,
    BigDecimal totalExpense
) {}