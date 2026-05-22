package com.finance.api.service;

import com.finance.api.dto.request.CreateTransactionRequest;
import com.finance.api.dto.request.UpdateTransactionRequest;
import com.finance.api.dto.response.CategorySummaryDto;
import com.finance.api.dto.response.DashboardSummaryResponse;
import com.finance.api.dto.response.MonthlySummaryDto;
import com.finance.api.dto.response.TransactionResponse;
import com.finance.api.entity.Transaction;
import com.finance.api.exception.BusinessException;
import com.finance.api.exception.ResourceNotFoundException;
import com.finance.api.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionService {
    
    private final TransactionRepository transactionRepository;
    private final CategoryService categoryService;
    
    @Transactional
    public Transaction createTransaction(UUID userId, CreateTransactionRequest request) {
        validateCategory(request.categoryId(), userId);
        
        Transaction transaction = Transaction.builder()
            .description(request.description())
            .amount(request.amount().abs())
            .type(request.type())
            .date(request.date())
            .categoryId(request.categoryId())
            .userId(userId)
            .notes(request.notes())
            .build();
        
        transaction = transactionRepository.save(transaction);
        log.info("Transaction created: {} for user: {}", transaction.getId(), userId);
        
        return transaction;
    }
    
    @Transactional(readOnly = true)
    public Page<TransactionResponse> findAllByUserId(
        UUID userId, 
        String type, 
        UUID categoryId, 
        LocalDate startDate, 
        LocalDate endDate,
        int page, 
        int size, 
        String sortBy, 
        String direction) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.fromString(direction), sortBy));
        
        Page<Transaction> transactions;
        
        if (type != null && !type.isEmpty() && categoryId != null) {
            transactions = transactionRepository.findByUserIdAndTypeAndCategoryIdAndDateBetween(
                userId, Transaction.Type.valueOf(type), categoryId, startDate, endDate, pageable);
        } else if (type != null && !type.isEmpty()) {
            transactions = transactionRepository.findByUserIdAndTypeAndDateBetween(
                userId, Transaction.Type.valueOf(type), startDate, endDate, pageable);
        } else if (categoryId != null) {
            transactions = transactionRepository.findByUserIdAndCategoryIdAndDateBetween(
                userId, categoryId, startDate, endDate, pageable);
        } else if (startDate != null && endDate != null) {
            transactions = transactionRepository.findByUserIdAndDateBetween(
                userId, startDate, endDate, pageable);
        } else {
            transactions = transactionRepository.findByUserId(userId, pageable);
        }
        
        return transactions.map(t -> {
            String categoryName = t.getCategoryId() != null 
                ? categoryService.findByIdAndUserId(t.getCategoryId(), userId).getName() 
                : null;
            return TransactionResponse.from(t, categoryName);
        });
    }
    
    @Transactional(readOnly = true)
    public TransactionResponse findById(UUID id, UUID userId) {
        Transaction transaction = transactionRepository.findByIdAndUserId(id, userId)
            .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with id: " + id));
        
        String categoryName = transaction.getCategoryId() != null
            ? categoryService.findByIdAndUserId(transaction.getCategoryId(), userId).getName()
            : null;
        
        return TransactionResponse.from(transaction, categoryName);
    }
    
    @Transactional
    public TransactionResponse updateTransaction(UUID id, UUID userId, UpdateTransactionRequest request) {
        Transaction transaction = transactionRepository.findByIdAndUserId(id, userId)
            .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with id: " + id));
        
        if (request.description() != null) {
            transaction.setDescription(request.description());
        }
        
        if (request.amount() != null) {
            transaction.setAmount(request.amount().abs());
        }
        
        if (request.type() != null) {
            transaction.setType(request.type());
        }
        
        if (request.date() != null) {
            transaction.setDate(request.date());
        }
        
        if (request.categoryId() != null) {
            validateCategory(request.categoryId(), userId);
            transaction.setCategoryId(request.categoryId());
        } else if (request.categoryId() == null) {
            transaction.setCategoryId(null);
        }
        
        if (request.notes() != null) {
            transaction.setNotes(request.notes());
        }
        
        transaction = transactionRepository.save(transaction);
        
        String categoryName = transaction.getCategoryId() != null
            ? categoryService.findByIdAndUserId(transaction.getCategoryId(), userId).getName()
            : null;
        
        return TransactionResponse.from(transaction, categoryName);
    }
    
    @Transactional
    public void deleteTransaction(UUID id, UUID userId) {
        Transaction transaction = transactionRepository.findByIdAndUserId(id, userId)
            .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with id: " + id));
        
        transactionRepository.delete(transaction);
        log.info("Transaction deleted: {} for user: {}", id, userId);
    }
    
    @Transactional(readOnly = true)
    public DashboardSummaryResponse getDashboardSummary(UUID userId) {
        LocalDate now = LocalDate.now();
        YearMonth currentMonth = YearMonth.from(now);
        LocalDate startDate = currentMonth.atDay(1);
        LocalDate endDate = currentMonth.atEndOfMonth();
        
        BigDecimal totalIncome = transactionRepository.sumByUserIdAndTypeAndPeriod(
            userId, Transaction.Type.INCOME, startDate, endDate);
        
        BigDecimal totalExpense = transactionRepository.sumByUserIdAndTypeAndPeriod(
            userId, Transaction.Type.EXPENSE, startDate, endDate);
        
        BigDecimal currentBalance = transactionRepository.calculateBalanceByUserId(userId);
        
        return new DashboardSummaryResponse(
            currentBalance != null ? currentBalance : BigDecimal.ZERO,
            totalIncome != null ? totalIncome : BigDecimal.ZERO,
            totalExpense != null ? totalExpense : BigDecimal.ZERO,
            currentMonth.toString()
        );
    }
    
    @Transactional(readOnly = true)
    public List<MonthlySummaryDto> getMonthlySummary(UUID userId) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusMonths(11).withDayOfMonth(1);
        
        List<Object[]> results = transactionRepository.findMonthlyGroupedByYearMonth(
            userId, startDate, endDate);
        
        return results.stream()
            .map(row -> new MonthlySummaryDto(
                ((Number) row[0]).intValue(),
                ((Number) row[1]).intValue(),
                (BigDecimal) row[2],
                (BigDecimal) row[3]
            ))
            .toList();
    }
    
    @Transactional(readOnly = true)
    public List<CategorySummaryDto> getTransactionsByCategory(UUID userId, LocalDate startDate, LocalDate endDate) {
        if (startDate == null) {
            startDate = LocalDate.now().withDayOfMonth(1);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        
        List<Object[]> results = transactionRepository.findTransactionsByCategory(userId, startDate, endDate);
        
        return results.stream()
            .map(CategorySummaryDto::from)
            .toList();
    }
    
    private void validateCategory(UUID categoryId, UUID userId) {
        if (categoryId != null) {
            categoryService.findByIdAndUserId(categoryId, userId);
        }
    }
}