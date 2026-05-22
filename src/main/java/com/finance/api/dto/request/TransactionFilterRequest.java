package com.finance.api.dto.request;

import java.time.LocalDate;

public record TransactionFilterRequest(
    String type,
    UUID categoryId,
    LocalDate startDate,
    LocalDate endDate,
    Integer page,
    Integer size,
    String sortBy,
    String direction
) {
    public Integer getPage() {
        return page != null ? page : 0;
    }
    
    public Integer getSize() {
        return size != null ? size : 20;
    }
    
    public String getSortBy() {
        return sortBy != null ? sortBy : "date";
    }
    
    public String getDirection() {
        return direction != null ? direction : "DESC";
    }
}