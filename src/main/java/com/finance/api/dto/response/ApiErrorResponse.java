package com.finance.api.dto.response;

import java.util.List;

public record ApiErrorResponse(
    String type,
    String title,
    int status,
    String detail,
    String instance,
    java.time.Instant timestamp,
    List<FieldError> errors
) {
    public record FieldError(
        String field,
        String message
    ) {}
}