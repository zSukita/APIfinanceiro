package com.finance.api.dto.response;

import java.math.BigDecimal;

public record DashboardSummaryResponse(
    BigDecimal currentBalance,
    BigDecimal totalIncome,
    BigDecimal totalExpense,
    String period
) {}