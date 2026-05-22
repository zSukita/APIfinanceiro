package com.finance.api.repository;

import com.finance.api.entity.Transaction;
import com.finance.api.entity.Transaction.Type;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    
    Page<Transaction> findByUserId(UUID userId, Pageable pageable);
    
    Page<Transaction> findByUserIdAndType(UUID userId, Type type, Pageable pageable);
    
    Page<Transaction> findByUserIdAndCategoryId(UUID userId, UUID categoryId, Pageable pageable);
    
    Page<Transaction> findByUserIdAndDateBetween(UUID userId, LocalDate startDate, LocalDate endDate, Pageable pageable);
    
    Page<Transaction> findByUserIdAndTypeAndDateBetween(
        UUID userId, Type type, LocalDate startDate, LocalDate endDate, Pageable pageable);
    
    Page<Transaction> findByUserIdAndCategoryIdAndDateBetween(
        UUID userId, UUID categoryId, LocalDate startDate, LocalDate endDate, Pageable pageable);
    
    Optional<Transaction> findByIdAndUserId(UUID id, UUID userId);
    
    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.userId = :userId AND t.type = 'INCOME'")
    BigDecimal sumIncomeByUserId(@Param("userId") UUID userId);
    
    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.userId = :userId AND t.type = 'EXPENSE'")
    BigDecimal sumExpenseByUserId(@Param("userId") UUID userId);
    
    @Query("SELECT COALESCE(SUM(CASE WHEN t.type = 'INCOME' THEN t.amount ELSE 0 END) - " +
           "SUM(CASE WHEN t.type = 'EXPENSE' THEN t.amount ELSE 0 END), 0) " +
           "FROM Transaction t WHERE t.userId = :userId")
    BigDecimal calculateBalanceByUserId(@Param("userId") UUID userId);
    
    @Query("SELECT COALESCE(SUM(CASE WHEN t.type = 'INCOME' THEN t.amount ELSE 0 END) - " +
           "SUM(CASE WHEN t.type = 'EXPENSE' THEN t.amount ELSE 0 END), 0) " +
           "FROM Transaction t WHERE t.userId = :userId AND " +
           "t.date >= :startDate AND t.date <= :endDate")
    BigDecimal calculateBalanceByUserIdAndPeriod(
        @Param("userId") UUID userId, 
        @Param("startDate") LocalDate startDate, 
        @Param("endDate") LocalDate endDate);
    
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.userId = :userId AND t.type = :type AND " +
           "t.date >= :startDate AND t.date <= :endDate")
    BigDecimal sumByUserIdAndTypeAndPeriod(
        @Param("userId") UUID userId,
        @Param("type") Type type,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate);
    
    @Query("SELECT NEW com.finance.api.dto.response.MonthlySummaryDto(" +
           "EXTRACT(YEAR FROM t.date), EXTRACT(MONTH FROM t.date), " +
           "COALESCE(SUM(CASE WHEN t.type = 'INCOME' THEN t.amount ELSE 0 END), 0), " +
           "COALESCE(SUM(CASE WHEN t.type = 'EXPENSE' THEN t.amount ELSE 0 END), 0)) " +
           "FROM Transaction t WHERE t.userId = :userId " +
           "AND t.date >= :startDate AND t.date <= :endDate " +
           "GROUP BY EXTRACT(YEAR FROM t.date), EXTRACT(MONTH FROM t.date) " +
           "ORDER BY EXTRACT(YEAR FROM t.date), EXTRACT(MONTH FROM t.date)")
    List<Object[]> findMonthlyGroupedByYearMonth(
        @Param("userId") UUID userId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate);
    
    @Query("SELECT NEW com.finance.api.dto.response.CategorySummaryDto(" +
           "c.id, c.name, c.type, COALESCE(SUM(t.amount), 0)) " +
           "FROM Category c LEFT JOIN Transaction t ON t.categoryId = c.id AND t.userId = :userId " +
           "AND t.date >= :startDate AND t.date <= :endDate " +
           "WHERE c.userId = :userId " +
           "GROUP BY c.id, c.name, c.type " +
           "ORDER BY COALESCE(SUM(t.amount), 0) DESC")
    List<Object[]> findTransactionsByCategory(
        @Param("userId") UUID userId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate);
    
    List<Transaction> findByUserIdAndDateBetweenOrderByDateDesc(
        UUID userId, LocalDate startDate, LocalDate endDate);
}