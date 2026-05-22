package com.finance.api.controller;

import com.finance.api.dto.request.CategorySummaryDto;
import com.finance.api.dto.response.DashboardSummaryResponse;
import com.finance.api.dto.response.MonthlySummaryDto;
import com.finance.api.service.TransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController {
    
    private final TransactionService transactionService;
    
    @GetMapping("/summary")
    public ResponseEntity<DashboardSummaryResponse> getSummary(@AuthenticationPrincipal Jwt jwt) {
        UUID userId = getUserIdFromJwt(jwt);
        DashboardSummaryResponse response = transactionService.getDashboardSummary(userId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/monthly")
    public ResponseEntity<List<MonthlySummaryDto>> getMonthlyData(@AuthenticationPrincipal Jwt jwt) {
        UUID userId = getUserIdFromJwt(jwt);
        List<MonthlySummaryDto> response = transactionService.getMonthlySummary(userId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/by-category")
    public ResponseEntity<List<CategorySummaryDto>> getByCategory(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        UUID userId = getUserIdFromJwt(jwt);
        List<CategorySummaryDto> response = transactionService.getTransactionsByCategory(userId, startDate, endDate);
        return ResponseEntity.ok(response);
    }
    
    private UUID getUserIdFromJwt(Jwt jwt) {
        if (jwt == null || jwt.getClaimAsString("sub") == null) {
            throw new IllegalArgumentException("User not authenticated");
        }
        return UUID.fromString(jwt.getClaimAsString("sub"));
    }
}